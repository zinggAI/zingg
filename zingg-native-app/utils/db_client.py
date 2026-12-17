"""
utils/db_client.py

Shared Databricks SDK client and config helpers for all app pages.
"""

import io
import os
import posixpath
import streamlit as st
from databricks.sdk import WorkspaceClient
from databricks.sdk.core import Config
from databricks.sdk.errors import PermissionDenied


def get_workspace_client() -> WorkspaceClient:
    """Returns a WorkspaceClient authenticated as the APP'S SERVICE PRINCIPAL
    (app authorization) -- required for cluster management, library
    installation, and writing notebooks into the Workspace"""
    return WorkspaceClient()


def get_current_user_email() -> str:
    """Returns the current user's email from the forwarded header, for
    display purposes."""
    return st.context.headers.get("X-Forwarded-Email", "")


_LEVELS = {"CAN_ATTACH_TO": 1, "CAN_RESTART": 2, "CAN_MANAGE": 3}


def get_current_user(w: WorkspaceClient) -> tuple[str, set]:
    """Returns the signed-in user's Databricks username and group names.
    Calls the Current User API with the user's own token (user authorization),
    so Databricks itself says who the user is. Returns ("", set()) when there
    is no user token, for example in a local run."""
    token = st.context.headers.get("X-Forwarded-Access-Token", "")
    if not token:
        return "", set()
    user_w = WorkspaceClient(host=w.config.host, token=token, auth_type="pat")
    me = user_w.current_user.me(attributes="userName,groups")
    groups = {g.display for g in (me.groups or []) if g.display}
    groups.add("users")  # every workspace user is in the built-in "users" group
    return me.user_name or "", groups


def _user_level(w: WorkspaceClient, cluster_id: str, user_name: str, groups: set) -> int:
    """Returns the user's highest permission level on the cluster, from the
    cluster's permission list: given to the user directly or to one of the
    user's groups. Returns 0 if there is none or the list cannot be read."""
    if not user_name:
        return 0
    try:
        acl = w.clusters.get_permissions(cluster_id).access_control_list or []
    except Exception:
        return 0
    best = 0
    for entry in acl:
        if (entry.user_name or "").lower() == user_name.lower() or entry.group_name in groups:
            for p in entry.all_permissions or []:
                level = p.permission_level.value if p.permission_level else ""
                best = max(best, _LEVELS.get(level, 0))
    return best


def assert_user_can(w: WorkspaceClient, cluster_id: str, user_name: str, groups: set,
                    needed: str) -> None:
    if _user_level(w, cluster_id, user_name, groups) < _LEVELS[needed]:
        raise PermissionError(f"Not allowed on cluster {cluster_id}")


def list_clusters(w: WorkspaceClient, user_name: str, groups: set):
    """Returns a list of (cluster_id, cluster_name, state) for clusters the
    current user can see, for the cluster-picker dropdown on the Get Started page."""
    clusters = []
    for c in w.clusters.list():
        if _user_level(w, c.cluster_id, user_name, groups) < _LEVELS["CAN_ATTACH_TO"]:
            continue
        clusters.append({
            "cluster_id": c.cluster_id,
            "name": c.cluster_name,
            "state": str(c.state) if c.state else "UNKNOWN",
            "spark_version": c.spark_version,
            "access_mode": str(getattr(c, "data_security_mode", "UNKNOWN")),
        })
    return clusters


def check_jar_installed(w: WorkspaceClient, cluster_id: str, jar_filename: str) -> bool:
    """Checks whether a JAR with this file name (for example zingg-0.7.0.jar) is
    already installed on the given cluster, wherever it is stored. Returns
    True/False."""
    for lib_status in w.libraries.cluster_status(cluster_id):
        lib = lib_status.library
        if lib and lib.jar and posixpath.basename(lib.jar) == jar_filename:
            return True
    return False


def volume_full_name(path: str) -> str:
    """Returns catalog.schema.volume for a /Volumes/<catalog>/<schema>/<volume>/...
    path. Raises ValueError for anything else (including '..' tricks)."""
    norm = posixpath.normpath(path)
    parts = norm.split("/")
    if len(parts) < 5 or parts[0] != "" or parts[1] != "Volumes" or not all(parts[2:5]):
        raise ValueError("Path must be inside a Volume, for example /Volumes/<catalog>/<schema>/<volume>")
    return ".".join(parts[2:5])


# Databricks: creating, replacing or deleting files in a Volume needs both READ VOLUME
# and WRITE VOLUME; ALL PRIVILEGES includes both.
_VOLUME_READ = {"READ_VOLUME", "ALL_PRIVILEGES"}
_VOLUME_WRITE = {"WRITE_VOLUME", "ALL_PRIVILEGES"}
# Databricks: reaching a Volume also needs USE CATALOG on its catalog and USE SCHEMA
# on its schema.
_USE_CATALOG = {"USE_CATALOG", "ALL_PRIVILEGES"}
_USE_SCHEMA = {"USE_SCHEMA", "ALL_PRIVILEGES"}


class AppCannotReadPermissions(PermissionError):
    """The app's service principal may not read who has which rights on the
    Volume (it needs READ METADATA), so it cannot check the user's rights.
    """


def _app_denied_message(w: WorkspaceClient, securable_type: str, full_name: str,
                        error: Exception) -> str:
    """Message for users and admins when the app's service principal is not
    allowed to read the grants on a Volume, its schema or its catalog."""
    catalog = full_name.split(".")[0]
    return f"Please provide the READ METADATA permission on catalog `{catalog}` to the app service principal."


def _effective_privileges(w: WorkspaceClient, securable_type: str, full_name: str,
                          user_name: str) -> set:
    """Returns the set of privilege names the user has on one object. Databricks
    works out the user's groups (built-in ones such as "account users" included)
    and privileges inherited from parent objects. Returns an empty set if the
    list cannot be read, so every check built on it fails closed."""
    granted = set()
    try:
        token = None
        while True:  # the list is paged; keep reading until there is no next page
            page = w.grants.get_effective(securable_type=securable_type, full_name=full_name,
                                          principal=user_name, page_token=token)
            for entry in page.privilege_assignments or []:
                for p in entry.privileges or []:
                    granted.add(getattr(p.privilege, "value", p.privilege))
            token = page.next_page_token
            if not token:
                break
    except PermissionDenied as e:
        # The app itself is not allowed to read the grants (missing READ METADATA).
        print(f"ERROR app cannot read permissions on {securable_type} {full_name}: "
              f"{str(e).split(' Config:')[0].strip()}", flush=True)
        raise AppCannotReadPermissions(_app_denied_message(w, securable_type, full_name, e)) from e
    except Exception:
        return set()
    return granted


def assert_user_can_write_volume(w: WorkspaceClient, path: str, user_name: str) -> None:
    """Raises PermissionError unless the signed-in user (directly or through a
    group) has READ VOLUME and WRITE VOLUME on the Volume that holds path. The
    app writes with its own service principal, so this must pass before every
    write. Fails closed: if the privileges cannot be read, the write is refused."""
    if not user_name:
        raise PermissionError("Not allowed to write to this Volume")
    full_name = volume_full_name(path)
    catalog, schema, _ = full_name.split(".")

    # Volume privileges only count if the user can also reach the parents.
    volume_p = _effective_privileges(w, "volume", full_name, user_name)
    schema_p = _effective_privileges(w, "schema", f"{catalog}.{schema}", user_name)
    catalog_p = _effective_privileges(w, "catalog", catalog, user_name)

    if not (catalog_p & _USE_CATALOG
            and schema_p & _USE_SCHEMA
            and volume_p & _VOLUME_READ
            and volume_p & _VOLUME_WRITE):
        raise PermissionError(f"Not allowed to write to Volume {full_name}")


def install_jar(w: WorkspaceClient, cluster_id: str, jar_volume_path: str,
                user_name: str, groups: set, bundled_jar_local_path: str = None) -> None:
    """Installs the Zingg OSS JAR on the given cluster via the Libraries API.
    """
    from databricks.sdk.service.compute import Library
    # Installing a library changes the cluster, so the user needs Can Manage on it.
    assert_user_can(w, cluster_id, user_name, groups, "CAN_MANAGE")
    jar_volume_path = posixpath.normpath(jar_volume_path)
    # The JAR is uploaded as the app's service principal, so check the user may write to the Volume.
    assert_user_can_write_volume(w, jar_volume_path, user_name)
    print(f"AUDIT user={user_name} action=install_jar cluster={cluster_id} jar={jar_volume_path}", flush=True)

    if bundled_jar_local_path:
        with open(bundled_jar_local_path, "rb") as f:
            content = f.read()
        w.files.upload(jar_volume_path, io.BytesIO(content), overwrite=True)

    w.libraries.install(cluster_id=cluster_id, libraries=[Library(jar=jar_volume_path)])


def upload_bundled_folder(w: WorkspaceClient, local_folder: str, volume_folder: str,
                          user_name: str) -> None:
    """Copies every file under local_folder (part of the app's own files) to
    volume_folder in a Unity Catalog Volume, keeping the folder layout.

    Checks the user's WRITE VOLUME permission first. A file that already exists
    at the same path is overwritten.
    """
    volume_folder = posixpath.normpath(volume_folder)
    assert_user_can_write_volume(w, volume_folder, user_name)

    print(f"AUDIT user={user_name} action=upload_folder target={volume_folder}", flush=True)

    for root, _, files in os.walk(local_folder):
        for name in files:
            local_path = os.path.join(root, name)
            rel_path = os.path.relpath(local_path, local_folder).replace(os.sep, "/")
            with open(local_path, "rb") as f:
                w.files.upload(f"{volume_folder}/{rel_path}", io.BytesIO(f.read()), overwrite=True)


def restart_cluster(w: WorkspaceClient, cluster_id: str, user_name: str, groups: set) -> str:
    """Starts or restarts the given cluster, whichever is correct for its
    current state. Uses the SDK's own ensure_cluster_is_running() helper,
    which handles the PENDING/RUNNING/TERMINATED state distinction internally
    """
    assert_user_can(w, cluster_id, user_name, groups, "CAN_RESTART")
    print(f"AUDIT user={user_name} action=start_cluster cluster={cluster_id}", flush=True)
    w.clusters.ensure_cluster_is_running(cluster_id)
    return "started (or confirmed already running)"


def restart_running_cluster(w: WorkspaceClient, cluster_id: str, user_name: str,
                            groups: set) -> str:
    """Explicitly restarts a cluster that is currently running (e.g. to pick
    up a newly installed library). Only call this when the cluster is known
    to be running -- restart() is invalid on a terminated cluster."""
    assert_user_can(w, cluster_id, user_name, groups, "CAN_RESTART")
    print(f"AUDIT user={user_name} action=restart_cluster cluster={cluster_id}", flush=True)
    w.clusters.restart(cluster_id)
    return "restarted"


def deploy_notebook_template(w: WorkspaceClient, template_local_path: str,
                             target_folder: str, target_filename: str,
                             user_name: str) -> tuple[str, bool]:
    """Deploys one bundled template notebook (a plain .ipynb file, tracked
    in this app's own Git repo alongside app.yaml, the JAR, etc.) to
    target_folder/target_filename in the Workspace.

    Never overwrites an existing file. If that exact path already exists,
    does nothing and returns (path, False). Returns (path, True) if newly
    written.

    template_local_path: a LOCAL filesystem path (the running app's own
    checked-out files, same as how install_jar reads the bundled JAR).
    """
    from databricks.sdk.service.workspace import ImportFormat

    target_folder = posixpath.normpath(target_folder)

    if not target_folder.startswith("/Workspace/"):
        raise ValueError(
            f"target_folder must be a Workspace path starting with /Workspace/ "
            f"(got: {target_folder}). Notebooks cannot be stored under /Volumes/."
        )

    home = f"/Workspace/Users/{user_name}".lower()
    if not user_name or not (target_folder.lower() + "/").startswith(home + "/"):
        raise PermissionError(f"Not allowed on folder {target_folder}")

    target_path = f"{target_folder.rstrip('/')}/{target_filename}"

    try:
        w.workspace.get_status(target_path)
        return target_path, False  # already exists, untouched
    except Exception:
        pass  # doesn't exist yet -- safe to write

    print(f"AUDIT user={user_name} action=deploy_notebook path={target_path}", flush=True)
    w.workspace.mkdirs(target_folder)

    with open(template_local_path, "rb") as f:
        content = f.read()

    try:
        w.workspace.upload(target_path, content, format=ImportFormat.JUPYTER, overwrite=False)
    except Exception as e:
        if "does not exist" in str(e):
            raise RuntimeError(
                f"Could not write to {target_folder}. This folder exists, "
                f"but the app's service principal likely lacks write "
                f"permission on it. Grant the app's service principal "
                f"'Can Manage' permission on this Workspace "
                f"folder, then try again. Original error: {e}"
            ) from e
        raise

    return target_path, True


def deploy_notebook_set(w: WorkspaceClient, app_local_dir: str,
                        notebooks: list, target_folder: str, user_name: str) -> list:
    """Deploys a linked SET of modular notebooks into the SAME target_folder,
    preserving each one's original filename exactly.

    app_local_dir: the app's own local root directory (e.g.
    os.path.dirname(os.path.dirname(__file__)) from the calling page).
    """
    results = []
    for nb in notebooks:
        local_path = os.path.join(app_local_dir, nb["relative_path"])
        try:
            path, was_new = deploy_notebook_template(w, local_path, target_folder, nb["filename"], user_name)
            results.append({"display_name": nb["display_name"], "path": path, "was_new": was_new, "error": None})
        except Exception as e:
            results.append({"display_name": nb["display_name"], "path": None, "was_new": False, "error": str(e)})
    return results