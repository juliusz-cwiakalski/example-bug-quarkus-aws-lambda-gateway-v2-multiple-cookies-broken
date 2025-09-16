# quarkus-aws-lambda-gateway-v2-without-cookies

This is an example project demonstrating the issue with cookies when using Quarkus as AWS Lambda with API Gateway v2.

## How to reproduce

First build lambda function:

```shell
./gradlew build -Dquarkus.package.jar.enabled=true -Dquarkus.package.jar.type=legacy-jar -Dquarkus.native.enabled=false
```

Then locally invoke lambda function:

```shell
sam local invoke --template ./build/sam.jvm.yaml -e ./example-gateway-event.json
```

To debug it call

```shell
sam local invoke --template ./build/sam.jvm.yaml -e ./example-gateway-event.json --debug-port 5858 
```

And then connect from your IDE to localhost:5858

## Actual output

Response is produced from [PingController](src/main/java/com/cwiakalski/example/bug/PingController.java)

Actual output contains cookies merged into single header:

```json
{
  "statusCode": 200,
  "headers": {
    "content-length": "40",
    "Set-Cookie": "cookie1=value1;Version=1;Path=/;Max-Age=3600;Secure;HttpOnly;SameSite=Lax,cookie2=value2;Version=1;Path=/;Max-Age=3600;Secure;HttpOnly;SameSite=Lax",
    "Content-Type": "application/json"
  },
  "multiValueHeaders": null,
  "cookies": null,
  "body": "{\"status\":\"ok\",\"rootPath\":\"Hello hello\"}",
  "isBase64Encoded": false
}
```

## Expected output

Expected output should contain cookies in dedicated `cookies` array.
See

- Discussion about returning multiple cookies: https://stackoverflow.com/a/73615532
- Payload v2
  structure https://docs.aws.amazon.com/apigateway/latest/developerguide/http-api-develop-integrations-lambda.html

```json
{
  "statusCode": 200,
  "headers": {
    "content-length": "40",
    "Content-Type": "application/json"
  },
  "multiValueHeaders": null,
  "cookies": [
    "cookie1=value1;Version=1;Path=/;Max-Age=3600;Secure;HttpOnly;SameSite=Lax",
    "cookie2=value2;Version=1;Path=/;Max-Age=3600;Secure;HttpOnly;SameSite=Lax"
  ],
  "body": "{\"status\":\"ok\",\"rootPath\":\"Hello hello\"}",
  "isBase64Encoded": false
}
```

As a result when Lambda is deployed to AWS and called via API Gateway v2 the cookies are not set in browser correctly if
there is more than one cookie.

## Bug reason and fix

The bug is caused by logic implemented
in [LambdaHttpHandler](https://github.com/quarkusio/quarkus/blob/71b94dd392f01194fa6a9b9d4bad28f2527cccc4/extensions/amazon-lambda-http/runtime/src/main/java/io/quarkus/amazon/lambda/http/LambdaHttpHandler.java#L112).

```java
 // Handle cookies separately to preserve commas in the header values
@Override
public void handleMessage(Object msg) {
    try {
        //log.info("Got message: " + msg.getClass().getName());

        if (msg instanceof HttpResponse res) {
            responseBuilder.setStatusCode(res.status().code());

            final Map<String, String> headers = new HashMap<>();
            responseBuilder.setHeaders(headers);
            for (String name : res.headers().names()) {
                final List<String> allForName = res.headers().getAll(name);
                if (allForName == null || allForName.isEmpty()) {
                    continue;
                }
                // Handle cookies separately to preserve commas in the header values
                if ("set-cookie".equals(name)) {
                    responseBuilder.setCookies(allForName);
                    continue;
                }
                //...
            }
        }
    }
}
```

Unfortunately in the lambda runtime context the `msg` is of type `io.vertx.core.http.impl.AssembledFullHttpResponse`
that has headers as instance of `io.vertx.core.http.impl.headers.HeadersMultiMap`
that is case insensitive and apparently converts all the headers names to Camel-Kebab-Case.
As a result the check for `"set-cookie"` fails cause the actual name is `"Set-Cookie"`.

To fix it it's sufficient to change the check to:

```java
if("set-cookie".equalsIgnoreCase(name)){
        responseBuilder.

setCookies(allForName);
    continue;
            }
```


