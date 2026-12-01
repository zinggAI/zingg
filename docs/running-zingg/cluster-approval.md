---
description: >-
  Put your data stewards in control. Approve the records that matter, move
  them to the right cluster, and lock those decisions in.
tags:
  - ent
  - tag: enterprise-only
    primary: true
---

# Approve Records

{% hint style="warning" icon="clock" %}
**Coming soon.** Record Approval will be available in an upcoming Zingg Enterprise release.
{% endhint %}

{% hint style="info" icon="right-long" %}
**Enterprise only.** Human sign-off on individual records, with decisions that are preserved across every incremental run.
{% endhint %}

Machine learning gets you 99% of the way to a clean identity graph, in a fraction of the time manual matching would take. Record Approval helps you close the last mile.

Your data stewards and domain experts look at the records Zingg is least sure about. For each one, they confirm that it belongs where it is, take its approval away, or move it to a better cluster. Everything else keeps flowing through Zingg's automated pipeline. You get the speed of automation and the confidence of human judgment, without having to choose between them.

### Why teams need it

* **Focus expert time where it counts.** Approve only the records that need a human eye. No more reviewing thousands of obvious matches.
* **Fix a mistake in minutes.** Move a record to the right cluster, or give it a cluster of its own, with one line in a file.
* **Your decision sticks.** Approved records keep their Zingg ID in future incremental runs.
* **Built for governance.** Every approved record carries who approved it and when, which is useful for compliance, audits and regulated industries.
* **No separate system to adopt.** Approval is a phase of Zingg itself. You run it the same way as the match and incremental phases, on Spark or Snowflake.

### When to use Record Approval

Use it when a wrong match is expensive:

* **Financial services and compliance.** Linking counterparties to sanctions or watch lists, or resolving customers for KYC and AML.
* **Healthcare and life sciences.** Patient and provider records, where merging two different people is a serious error.
* **B2B and master data.** Companies with similar names that are in fact separate legal entities.
* **Any high-stakes domain** where subject matter experts know something the model cannot.

### How it works

1. **Match.** Run the [match](run-the-match-phase.md) or [incremental](run-incremental-matching.md) phase. Zingg builds clusters and assigns a Zingg ID to every record.
2. **Review.** Your stewards review the output and decide which records to approve, and which to move.
3. **Write the assignments.** List those records in a file or table, one row per record. See [the assignments](#the-assignments) below.
4. **Run the approve phase.** Zingg applies your assignments to the output.
5. **Keep going.** Records you approved stay approved in later incremental runs.

When the approve phase runs, Zingg:

* sets the approved flag, the approver and the approval time on every record in your assignments
* moves a record to another cluster if you gave it a different Zingg ID
* Rescores the clusters so their scores reflect their new members


### The assignments

The assignments are the records you want to approve or move, one row per record. They are read from a CSV file, a table or any other pipe Zingg supports.

| Column | Required? | Type | Default | What it holds |
| --- | --- | --- | --- | --- |
| Primary key column(s) | **Mandatory** | Same as in your main config | None | The primary key of the record, as defined in your [Zingg configuration](configure-zingg.md). It tells Zingg which record you mean. Every record must be in the output. |
| `ZINGG_ID` | Optional | `string` | None. The record stays in its current cluster. | The cluster the record should be in. |
| `z_approved` | Optional | `int` | `1` (approved) | `1` approves the record. `-1` takes the approval away. |
| `z_approved_by` | Optional | `string` | The `user` from the approve configuration | Who approved the record. |

**Defaults.** If you leave out `z_approved`, or leave a value empty, the record is approved (`1`). If you leave out `z_approved_by`, or leave a value empty, the `user` from the approve configuration is recorded as the approver. So the simplest assignments file is just a list of primary keys, and every record in it is approved by the configured user.

**Data types.** The types are not flexible, so declare them as shown in the `schema` of the approval pipe. Keep `ZINGG_ID` and `z_approved_by` as `string` and `z_approved` as `int`. The primary key column must have the same type as it has in your output, otherwise Zingg cannot find the record. Do not put values such as `yes`, `true` or `2` in `z_approved`. Only `1` and `-1` are accepted.

The same record cannot be given twice in one run. Any other column in the assignments is ignored.

#### Where a record goes

The `ZINGG_ID` you give decides what happens to the record.

| You give | What happens |
| --- | --- |
| Nothing (empty, or no `ZINGG_ID` column) | The record stays in its cluster. Only its approval changes. |
| The `ZINGG_ID` of the cluster it is already in | The same: the record stays. |
| The `ZINGG_ID` of another cluster in the output | The record moves to that cluster. |
| A value which is not a `ZINGG_ID` of the output | A new cluster is created. Every record you give the same value goes together into that new cluster, which gets a new Zingg ID. |

For example:

```csv
id,ZINGG_ID,z_approved,z_approved_by
rec-1021,,1,Christian
rec-1022,f2642229-a23d-4218-a50b-9f9950254ffd,1,Christian
rec-1044,new-cluster-a,1,
rec-1045,new-cluster-a,1,
rec-1050,,-1,Harry
```

* `rec-1021` stays where it is and is approved by `Christian`.
* `rec-1022` is moved to the cluster `f2642229-...` and approved.
* `rec-1044` and `rec-1045` are moved together into a brand new cluster. Their approver is empty, so it is filled in from the `user` in the configuration.
* `rec-1050` stays where it is and has its approval taken away.

{% hint style="info" icon="right-long" %}
A record which only has its approval changed, without moving, does not need to be scored again. Only the clusters that gained or lost a record are.
{% endhint %}

### What approval writes to the output

Approval adds or updates these columns in the output:

| Column | Meaning |
| --- | --- |
| `ZINGG_ID` | The cluster of the record, changed if you moved it. |
| `z_approved` | The approval of the record. |
| `z_approved_by` | Who approved it. |
| `z_last_approved_at` | When it was last approved. One time is used for everything written in a run. |


### Validations: be careful with your assignments

Zingg trusts your decisions, so it is strict about the assignments you give it. Before it changes anything, it validates the whole file. If anything is wrong, the run stops and **nothing is written**. All the problems found are reported together, so you can fix them in one go.

Check these before you run the approve phase:

* **Primary key.** The primary key column must be in the assignments.
* **Records exist.** Every record must already be in the output. A typo in a key stops the run.
* **No repeats.** Give each record once. The same record cannot appear twice, even with the same values.
* **Valid approval.** `z_approved` must be `1` or `-1`. Anything else is refused.
* **No pass-through records.** A pass-through record cannot be approved or moved.
* **No moving into pass-through clusters.** A record cannot be moved into the cluster of a pass-through record.

{% hint style="warning" icon="triangle-exclamation" %}
**Pass-through records are never approved.** [Pass-through](pass-through.md) records are excluded from matching on purpose, so there is nothing for a steward to approve. They cannot be approved or moved, and no record can be moved to their cluster.
{% endhint %}

### Configure

The approve phase needs the same base configuration as your match phase, plus the following.

All of these fields are mandatory.

| Field       | What it is |
|-------------| --- |
| `config`    | The parent configuration: the same Zingg config file you used for the match phase. The approve phase uses its field definitions, primary key, model and output. |
| `approval`  | The pipe with the assignments. |
| `user`      | The approver recorded for every assignment that has no `z_approved_by` of its own. It cannot be blank. |
| `outputTmp` | A temporary location Zingg uses while writing the result. |

{% tabs %}
{% tab title="Enterprise Python" %}
The Python API for the approve phase will be documented when the feature is released.
{% endtab %}

{% tab title="Enterprise JSON" %}
To run with the command line on Spark, create an `approveConf.json` file:

```json
{
  "config": "config.json",
  "approval": [
    {
      "name": "assignments",
      "format": "csv",
      "props": {
        "location": "assignments.csv",
        "delimiter": ",",
        "header": true
      },
      "schema": "id string, ZINGG_ID string, z_approved int, z_approved_by string"
    }
  ],
  "user": "Christian",
  "outputTmp": {
    "name": "approve_temp",
    "format": "csv",
    "props": {
      "location": "/tmp/zinggOutputApprove_tmp",
      "delimiter": ",",
      "header": true
    }
  }
}
```

`config` is the parent configuration, the same `config.json` you used for the match phase. The `schema` lists the columns of your assignments, with the types described in [the assignments](#the-assignments). Leave out `ZINGG_ID`, `z_approved` or `z_approved_by` if you do not need them. The primary key column (`id` here) is the only one you cannot leave out.

**Run With**

```bash
./scripts/zingg.sh \
  --phase approve \
  --conf <location to approveConf.json> \
  <optional --properties-file path to zingg.conf>
```

The output is changed in place, at the output location of your `config.json`. There is no separate output location for approval.
{% endtab %}

{% tab title="Enterprise Snowflake" %}
Zingg on Snowflake can be run either from a terminal via the CLI, or natively inside Snowflake as a job service.

### CLI (terminal)

Create an `approveConf.json` file:

```json
{
  "config": "path-to-config-file/configSnow.json",
  "approval": [
    {
      "name": "ASSIGNMENTS",
      "format": "snowflake",
      "props": {
        "table": "ASSIGNMENTS"
      },
      "schema": "id string, ZINGG_ID string, z_approved int, z_approved_by string"
    }
  ],
  "user": "Christian",
  "outputTmp": {
    "name": "approve_temp",
    "format": "snowflake",
    "props": {
      "table": "approve_temp"
    }
  }
}
```

**Run With**

```bash
./scripts/zingg.sh \
  --phase approve \
  --conf <location to approveConf.json> \
  --properties-file ./snowflakeConn.properties
```

`config` in `approveConf.json` is the parent configuration, the same `configSnow.json` you used for the match phase.

### Snowflake (job service)

Run the phase as an asynchronous job service inside your Snowflake compute pool.

```sql
EXECUTE JOB SERVICE
IN COMPUTE POOL CONTAINER_ZINGG_POOL
NAME = ZINGG_APPROVE_ASYNC_JOB_SERVICE
ASYNC = true
EXTERNAL_ACCESS_INTEGRATIONS = (ALLOW_ALL_EAI)
FROM @specs SPECIFICATION_TEMPLATE_FILE = '<zingg-job-spec-file>'
USING (PHASE => 'approve', CONFIG => '<config-name>');
```

`<zingg-job-spec-file>` defines the container and job service configuration Zingg needs to run inside Snowpark Container Services. It is maintained by your administrator and referenced from your `@specs` stage.

`<config-name>` is the name of your approve configuration json file (e.g. `approveConf.json`).

**Monitor the job**

```sql
SELECT SYSTEM$GET_SERVICE_LOGS('ZINGG_APPROVE_ASYNC_JOB_SERVICE', 0, 'zingg-async-job-container');
```

`zingg-async-job-container` refers to the container name defined in the job specification.

**Stop the compute pool**

Once the job completes, stop the compute pool to release resources.

```sql
ALTER COMPUTE POOL CONTAINER_ZINGG_POOL STOP ALL;
```
{% endtab %}

{% tab title="Notebook" %}
A notebook example for the approve phase will be added when the feature is released.
{% endtab %}
{% endtabs %}

{% hint style="success" icon="right-long" %}
**Want early access?** Talk to us about Zingg Enterprise at [Contact Us](https://www.zingg.ai/company/contact/contact).
{% endhint %}
