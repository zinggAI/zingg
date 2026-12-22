---
description: >-
  Configure Zingg pipes for CSV, Parquet, Avro, JSON, TSV, and Excel (XLS and
  XLSX) flat file formats.
---

# Connect File Formats

{% hint style="success" icon="right-long" %}
New to Zingg pipes? Understand how pipes work before configuring them - [Pipes and data connections](pipes-and-data-connections.md).
{% endhint %}

This page covers standalone flat file connections - reading and writing files directly from a local path or mounted file system.

For files stored in cloud platforms, use the format sections within each platform tab.

* Files on Databricks or Fabric - Connect cloud warehouses
* Files on S3 - Connect cloud storage

{% hint style="success" icon="right-long" %}
All file formats shown here are available in Community and Enterprise.

The only edition difference is the pipe class in the Python API:

* `CsvPipe` for Community
* `ECsvPipe` for Enterprise
{% endhint %}

{% tabs %}
{% tab title="CSV" %}
### Python API - Community

```python
from zingg.client import*
from zingg.pipes import*

schema = "field1 string, \
field2 string, field3 string"

inputPipe = CsvPipe("csvInput", "/path/to/input.csv", schema)
args.setData(inputPipe)

outputPipe = CsvPipe("csvOutput", "/path/to/output")
args.setOutput(outputPipe)
```

### Python API - Enterprise

{% hint style="info" icon="right-long" %}
Enterprise uses ECsvPipe. The pipe setup is identical - only the class `name` and `import` changes.
{% endhint %}

```python
from zinggEC.enterprise.common.epipes import*
from zinggEC.enterprise.common.EArguments import*

schema = "field1 string, \
field2 string, field3 string"

inputPipe = ECsvPipe("csvInput", "/path/to/input.csv", schema)
args.setData(inputPipe)

outputPipe = ECsvPipe("csvOutput", "/path/to/output")
outputPipe.setHeader("true")
args.setOutput(outputPipe)
```

### JSON Config

```json
{
  "data" : [ {
    "name" : "csvInput",
    "format" : "csv",
    "props" : {
      "location" : "/path/to/input.csv",
      "delimiter" : ",",
      "header" : "true"
    },
    "schema" : "field1 string,
    field2 string,
    field3 string "
  } ],
  "output" : [ {
    "name" : "csvOutput",
    "format" : "csv",
    "props" : {"location" : "/path/to/output", "header" : "true"}
  } ]
}
```

{% hint style="success" icon="right-long" %}
If your CSV has no header row, set `header`: `false` and define the schema field explicitly.

Schema uses Spark SQL types: string, integer, double, date, timestamp.
{% endhint %}
{% endtab %}

{% tab title="Parquet" %}
### Python API

```python
from zingg.client import*
from zingg.pipes import*

parquetPipe = Pipe("parquetFiles", "parquet")
parquetPipe.addProperty("path", "/home/zingg")
args.setData(parquetPipe)
```

### **JSON Config**

{% hint style="danger" icon="right-long" %}
Parquet uses `path` as the property key, not `location` as CSV uses.
{% endhint %}

```json
{
  "data" : [ {
    "name" : "parquetFiles",
    "format" : "parquet",
    "props" : {
      "path" : "/home/zingg"
    }
  } ]
}
```
{% endtab %}

{% tab title="Avro" %}
### Python API

```python
from zingg.client import*
from zingg.pipes import*

avroPipe = Pipe("avroInput", "avro")
avroPipe.addProperty("path", "/path/to/input.avro")
args.setData(avroPipe)
```

### JSON Config

```json
{
  "data" : [ {
    "name" : "avroInput",
    "format" : "avro",
    "props" : {
      "path" : "/path/to/input.avro"
    }
  } ]
}
```
{% endtab %}

{% tab title="JSON" %}
### Python API

```python
from zingg.client import*
from zingg.pipes import*

jsonPipe = Pipe("jsonInput", "json")
jsonPipe.addProperty("path", "/path/to/input.json")
args.setData(jsonPipe)
```

### JSON Config

```json
{
  "data" : [ {
    "name" : "jsonInput",
    "format" : "json",
    "props" : {
      "path" : "/path/to/input.json"
    }
  } ]
}
```

{% hint style="info" icon="right-long" %}
* For multiline JSON files, add `multiLine`: `true` to props.
* For JSON Lines (one object per line), no additional props needed.
{% endhint %}
{% endtab %}
{% tab title="Excel (XLS/XLSX)" %}
Zingg reads and writes `.xls` and `.xlsx` files through the [spark-excel](https://github.com/crealytics/spark-excel) connector. Spark has no built-in Excel support, so add the connector jar to the classpath first.

Both `.xls` and `.xlsx` use the same format string, `com.crealytics.spark.excel`. When writing, the file extension in `location` decides the workbook format.

### Add the spark-excel jar

Pick the artifact that matches your Spark and Scala versions. The coordinate is `com.crealytics:spark-excel_<scala>:<spark>_<connector>`. For Spark 3.5.x and Scala 2.12, use `com.crealytics:spark-excel_2.12:3.5.1_0.20.4`.

Add it to your [runtime properties](../reference/runtime-properties.md) in `zingg.conf`:

```properties
# Option A - a downloaded jar (plus its transitive dependencies)
spark.jars=/path/to/spark-excel_2.12-3.5.1_0.20.4.jar

# Option B - let Spark resolve it from Maven
spark.jars.packages=com.crealytics:spark-excel_2.12:3.5.1_0.20.4
```

### Python API

```python
from zingg.client import*
from zingg.pipes import*

schema = "field1 string, field2 string, field3 string"

excelInput = Pipe("excelInput", "com.crealytics.spark.excel")
excelInput.addProperty("location", "/path/to/input.xlsx")
excelInput.addProperty("header", "true")
excelInput.addProperty("dataAddress", "'Sheet1'!A1")
excelInput.setSchema(schema)
args.setData(excelInput)

excelOutput = Pipe("excelOutput", "com.crealytics.spark.excel")
excelOutput.addProperty("location", "/path/to/output.xlsx")
excelOutput.addProperty("header", "true")
excelOutput.addProperty("dataAddress", "'output'!A1")
args.setOutput(excelOutput)
```

### JSON Config

```json
{
  "data" : [ {
    "name" : "excelInput",
    "format" : "com.crealytics.spark.excel",
    "props" : {
      "location" : "/path/to/input.xlsx",
      "header" : "true",
      "dataAddress" : "'Sheet1'!A1"
    },
    "schema" : "field1 string, field2 string, field3 string"
  } ],
  "output" : [ {
    "name" : "excelOutput",
    "format" : "com.crealytics.spark.excel",
    "props" : {
      "location" : "/path/to/output.xlsx",
      "header" : "true",
      "dataAddress" : "'output'!A1"
    }
  } ]
}
```

### Useful props

These are passed straight through to spark-excel.

| Property | Description |
| --- | --- |
| `header` | `true` if the first row holds column names. |
| `dataAddress` | Sheet and starting cell to read or write, for example `'Sheet1'!A1`. Defaults to the first sheet. |
| `inferSchema` | Infer column types when no `schema` is supplied. An explicit `schema` is more reliable. |
| `usePlainNumberFormat` | Read numeric cells without scientific or locale formatting. |

{% hint style="info" icon="right-long" %}
Tested with Spark 3.5.1, Scala 2.12 and `spark-excel_2.12:3.5.1_0.20.4`: a read and write round trip, and an end-to-end `match` run reading from and writing to `.xlsx`.
{% endhint %}
{% endtab %}
{% endtabs %}

<details>

<summary><strong>What about TSV?</strong></summary>

**TSV**

TSV uses the same CSV connector with a tab delimiter.

```json
{
  "data": [
    {
      "name": "tsvInput",
      "format": "csv",
      "props": {
        "location": "/path/to/input.tsv",
        "delimiter": "\t",
        "header": "true"
      }
    }
  ]
}
```

**Python API - Community**

```python
from zingg.client import *
from zingg.pipes import *

tsvPipe = CsvPipe(
    "tsvInput",
    "/path/to/input.tsv",
    schema
)
tsvPipe.addProperty("sep", "\t")
args.setData(tsvPipe)
```

{% hint style="success" icon="right-long" %}
For files on cloud platforms:

* Databricks and Fabric - [Connect Cloud Warehouses](connect-cloud-warehouses/)
* S3 - [Connect Cloud Storage](connect-cloud-storage.md)
{% endhint %}

</details>
