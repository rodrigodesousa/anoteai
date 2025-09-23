## AnotaAi Backend Challenge

This project is an API built using **Java, Java Spring, AWS Simple Queue Service(SQS and SNS), Mongo DB, AWS Simple Storage Service(S3) and AWS Lambda.**

## Table of Contents

- [Installation](#installation)
- [Configuration](#configuration)
- [Usage](#usage)
- [API Endpoints](#api-endpoints)
- [Database](#database)
- [Contributing](#contributing)

## Installation

1. Clone the repository:

2. Install dependencies with Maven

3. Create a configuration with your runtime environment variables with your AWS Credentials that are used in `application.properties`

```yaml
aws.region=us-east-1
aws.accessKeyId=${AWS_KEY_ID}
aws.secretKey=${AWS_SECRET}
```

**Config Values**

```yaml
AWS_KEY_ID=VALUE;AWS_SECRET=VALUE2
```

**Mongo**

1. Run in terminal:
```bash
docker compose up -d
```

2. Create a DB for mongo using mongo express: http://localhost:8081.

3. Log with admin:pass and create a database called 'product-catalog'.

## Usage

1. Start the application with Maven
2. The API will be accessible at http://localhost:8080

## API Endpoints
The API provides the following endpoints:

**API PRODUCT**
```markdown
POST /api/product - Create a new product
GET /api/product - Retrieve all products
PUT /api/product/{id} - Updates a product
DELETE /api/product/{id} - Delete a product
```

**BODY**
```json
{
  "title": "Produto para postar no tópico",
  "description": "",
  "ownerId": "4444444",
  "categoryId": "659d558b0304df732ddd4587",
  "price": 10000
}
```

**API CATEGORY**
```markdown
POST /api/category - Create a new category
GET /api/category - Retrieve all categories
PUT /api/category/{id} - Updates a category
DELETE /api/category/{id} - Delete a category
```

**BODY**
```json
{
  "id": "393948882828",
  "title": "Teste",
  "description": "",
  "ownerId": "4444444"
}
```
**LAMBDA FUNCTION TO UPDATE DATA JSON**
```markdown
import {S3Client, GetObjectCommand, PutObjectCommand } from "@aws-sdk/client-s3"

const client = new S3Client({region: "us-east-1"});

export const handler = async (event) => {
  try{
    for(const record of event.Records){
      console.log("Iniciando processamento de mensagem", record);

      const rowBody = JSON.parse(record.body);
      const body = JSON.parse(rowBody.Message);
      const ownerId = body.ownerId;

      try{
        var bucketName = "anotaai-catalog-marketplace-rodrigosousa";
        var fileName = `${ownerId}-catalog.json`;
        const catalog = await getS3Object(bucketName, fileName);
        const catalogData = JSON.parse(catalog);

        if(body.type == "product"){
          updateOrAddItem(catalogData.products, body);
        } else {
          updateOrAddItem(catalogData.categories, body);
        }

        await putS3Object(bucketName, fileName, JSON.stringify(catalogData));        
      }catch(e){
        if(e.message == "Erro ao obter objeto do S3"){
          const newCatalog = { products : [], categories: [] };
          if(body.type == "product"){
            newCatalog.products.push(body);
          } else {
            newCatalog.categories.push(body);
          }
          await putS3Object(bucketName, fileName, JSON.stringify(newCatalog));
        } else{
          console.log("Error", e);
          throw new Error("Erro ao processar mensagem");
        }
      }
    }

    return { status: "success" };
  }catch(e){
    console.log("Error", e);
    throw new Error("Erro no SQS");
  }
};

async function getS3Object(bucket, key){
  try{
    const command = new GetObjectCommand({
      Bucket: bucket,
      Key: key
    });
    const response = await client.send(command);
    //Lendo o stream e convertendo para string
    return streamToString(response.Body);
  }catch(e){
    throw new Error("Erro ao obter objeto do S3");
  }
};

function streamToString(stream) {
  return new Promise((resolve, reject) => {
    const chunks = [];
    stream.on('data', (chunk) => chunks.push(chunk));
    stream.on('end', () => resolve(Buffer.concat(chunks).toString('utf8')));
    stream.on('error', reject);
  });
}

async function putS3Object(bucket, key, data){
  try{
    const command = new PutObjectCommand({
      Bucket: bucket,
      Key: key,
      Body: data,
      ContentType: "application/json"
    });
    
    const putResult = await client.send(command);

    return putResult;
  }catch(e){
    console.log("Erro ao salvar objeto no S3");
    return;
  }
};

function updateOrAddItem(catalog, item){
  const index = catalog.findIndex((i) => i.id == item.id);
  if(index != -1){
    catalog[index] = {...catalog[index], ...item};
  }else{
    catalog.push(item);
  }
}

```
