# Zingg Entity Resolution and MDM

Zingg is an entity resolution engine that identifies and links duplicate or related records, such as customers, suppliers, or products, using machine learning. It resolves scattered records into one accurate view, running natively on your own data, with no data leaving your environment.

This app gets Zingg ready to run in your Databricks workspace. It sets up your cluster and deploys the Zingg notebooks you'll use to label data, train a model, and run matching.

## What this app does

1. Lets you pick an existing Databricks cluster to run Zingg on.
2. Installs the Zingg JAR on that cluster.
3. Deploys four Zingg notebooks into a Workspace folder of your choice:
   - **1. Setup**: configure your tables, fields, and match settings
   - **2. Label Training Data**: label candidate record pairs as matches or non-matches
   - **3. Generate Document**: produces a readable summary of your labelled data
   - **4. Train and Match**: trains the model and runs matching

Once the notebooks are deployed, you run them yourself, in order, directly in Databricks. This app does not run Zingg for you and does not read, store, or process your data or match results.

## Before you start

- A Databricks workspace with Unity Catalog enabled.
- A cluster with **Dedicated** access mode (formerly *single user*) and Databricks Runtime 16.4 LTS. Use an existing cluster or create a new one. The cluster does not need to be running; the app can start it.
- A Unity Catalog Volume for the Zingg JAR. The app does not create the Volume.

## Permissions required

The app does each action as its own service principal. Before it acts, it checks that you, the signed-in user, are allowed to do that action.

**For the app's service principal** (an admin sets this up once):

- Add your Volume to the app as a **Unity Catalog volume** resource with **Can read and write**. The app stores the JAR there.
- Give the service principal **Can Manage** on the cluster.
- Give the service principal **Can Edit** on your home folder (`/Workspace/Users/<you>/`), or on the folder inside it where you want the notebooks.
- Give the cluster's assigned user **READ VOLUME** on the Volume. The cluster needs this to load the JAR.

You can find the service principal name on the app's **Authorization** tab in Databricks.

**For you, the user:**

| Action in the app | Permission you need on the cluster |
|---|---|
| See the cluster in the list | **Can Attach To** or higher |
| Start or restart the cluster | **Can Restart** or higher |
| Install the Zingg JAR | **Can Manage** |

A permission given to one of your groups also counts. The app saves notebooks only in your own home folder, `/Workspace/Users/<you>/`.

## Steps to use this app

1. **Select your cluster.** Open the app and choose the cluster you want Zingg to run on from the dropdown.
2. **Install the Zingg JAR.** The app stores the JAR in the Volume attached to it. Click **Check if JAR is installed**. If it isn't, click **Install bundled JAR**. If prompted, restart the cluster so the JAR loads.
3. **Get the notebooks.** Enter a folder in your home folder (must start with `/Workspace/Users/<you>/`) and click **Get notebooks**. All four notebooks are deployed together, since they depend on each other.
4. **Open and run the notebooks.** Click **Open** next to each notebook to get a direct link. Attach each one to your cluster. Start with **1. Setup**, enter your own table names, fields, and match settings, then run the notebooks in order: Setup, Label Training Data, Generate Document, Train and Match.

## Support

- Documentation: [docs.zingg.ai](https://docs.zingg.ai)
- App guide: [Running Entity Resolution on Databricks With the Zingg App](https://www.zingg.ai/guides/running-entity-resolution-on-databricks-with-the-zingg-app)
- Community: [Zingg Slack](https://join.slack.com/t/zinggai/shared_invite/zt-w7zlcnol-vEuqU9m~Q56kLLUVxRgpOA)
- Zingg Enterprise (persistent Zingg IDs, incremental matching): [sonal@zingg.ai](mailto:sonal@zingg.ai)