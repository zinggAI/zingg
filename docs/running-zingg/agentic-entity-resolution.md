---
description: >-
  Run Zingg Community from an AI coding agent. Point it at a data source and it
  profiles the data, writes the config, labels pairs, trains, matches and
  reports duplicate clusters.
---

# Agentic Entity Resolution

{% hint style="success" icon="right-long" %}
**Prerequisites:** Docker installed and running, and an AI coding agent: Claude Code, Codex, Gemini CLI, Grok or another agent that reads `SKILL.md` or `AGENTS.md`. The agent pulls the Zingg image itself.
{% endhint %}

The [zingg-agentic-entity-resolution](https://github.com/zinggAI/zingg-agentic-entity-resolution) skill lets your agent run the Zingg workflow for you. You tell it where your data is, what a row represents and where you want the results. It does the rest in Docker.

{% embed url="https://www.youtube.com/watch?v=aGpHjPcFfHw" %}

### What the agent does

1. Asks for the source, the entity (person, company, product), your match rules, and the output format and destination.
2. Pulls the `zingg/zingg` Docker image and records its version.
3. Profiles the source with read-only access: row count, columns, blank rates, formats, parse problems.
4. Writes `config.json` starting from one of Zingg's own [examples](https://github.com/zinggAI/zingg/tree/main/examples), then sets the [field definitions and match types](../zingg-concepts/zingg-configuration/field-definition/match-types/), the input pipe and the output pipe.
5. Runs `findTrainingData`, then labels the pairs it shows by your match rules, and repeats. See [Label Training Pairs](create-training-data/label-training-pairs.md).
6. Runs `train`, then `match` on all rows.
7. Writes a report: rows in, clusters, cluster sizes, example clusters, label counts and every choice it made.

The source data is read, never changed.

### Install

Install steps differ for each agent. Follow the [README of the skill repository](https://github.com/zinggAI/zingg-agentic-entity-resolution#readme), which is kept up to date with the releases.

### Supported sources and outputs

The agent can use any source or output Zingg has a pipe for: files, cloud storage, relational databases, cloud warehouses and NoSQL stores. The list is in [Pipes and Data Connections](../connect-your-data/pipes-and-data-connections.md).

{% hint style="warning" icon="right-long" %}
**Early release.** Only a local CSV, run from Claude Code, has been tested end to end. For any other source, output format or agent, the skill follows the matching docs page and reports the exact error if a phase fails.
{% endhint %}

### Things to know

* **Labelling is the quality lever.** The agent judges each pair against the match rules you gave it. Too few matching pairs under-train the model and show up as over-merged clusters. The report states how many pairs of each kind were labelled, and you can ask for more rounds and a retrain.
* **Labelled pairs show real records.** For a database or warehouse source, the pairs are visible in your terminal and logs.
* **Credentials stay with you.** Set secrets as environment variables or put them in the config file yourself. Do not paste them into the chat.
* **Writing to a remote table or bucket** happens only after you confirm the exact target, and never to the source.
* **Community features only.** Enterprise features need a licence.

{% hint style="success" icon="right-long" %}
**Read more**: To check the clusters the agent produces, see [Interpret Output Score](../interpreting-results/interpret-output-scores.md).
{% endhint %}
