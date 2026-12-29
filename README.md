# Harmony QR Code Service

Turn a link, text, email address or phone number into a QR code, from a web page or a REST API. Built with Java 21 and Spring Boot.

![The Harmony web page, with options on the left and a QR code on the right](docs/screenshot.png)

## Features

- **Web page** with a live preview, image download, and light and dark modes. It works on phones too.
- **REST API** that returns the QR code as a PNG, JPEG or GIF image.
- **Four error correction levels**, so codes can still scan when partly damaged or covered.
- **Full Unicode support**, including emoji and non-Latin text.
- **Clear JSON errors** when a request is invalid.

## Quick start

You need [Java 21](https://adoptium.net/temurin/releases/?version=21). Gradle is included.

```bash
git clone https://github.com/mrNiiAmatey/Harmony-QRCode-Service.git
cd Harmony-QRCode-Service
sh gradlew bootRun
```

Then open <http://localhost:1030>. On Windows, use `gradlew.bat bootRun`.

To use a different port:

```bash
sh gradlew bootRun --args='--server.port=9090'
```

## API

### `GET /api/qrcode`

Returns a QR code image.

| Parameter | Required | Default | Allowed values |
|---|---|---|---|
| `contents` | Yes | | Any text that isn't blank |
| `size` | No | `250` | `150` to `350` (pixels) |
| `correction` | No | `L` | `L`, `M`, `Q`, `H` |
| `type` | No | `png` | `png`, `jpeg`, `gif` |

The correction level sets roughly how much of the code can be damaged and still scan: `L` 7%, `M` 15%, `Q` 25%, `H` 30%. Higher levels hold less data.

**Examples**

```bash
curl -G "http://localhost:1030/api/qrcode" \
  --data-urlencode "contents=Hello, world" \
  --output hello.png
```

```bash
curl -G "http://localhost:1030/api/qrcode" \
  --data-urlencode "contents=https://github.com/mrNiiAmatey" \
  -d size=300 -d correction=H -d type=jpeg \
  --output github.jpg
```

**Errors**

An invalid value returns `400` with a message. If several values are invalid, the first problem is reported, in the order `contents`, `size`, `correction`, `type`.

```json
{ "error": "Image size must be between 150 and 350 pixels" }
```

Text that is too long to fit in a QR code returns `500` with `Failed to generate QR code`.

> `contents` is part of the URL, so it can end up in server and proxy logs. Don't use it for passwords or other secrets.

### `GET /api/health`

Returns `200` with an empty body when the service is running.

## Tests

```bash
sh gradlew test
```

The 25 tests cover image formats, sizes, correction levels, validation order and special characters. One test generates a code containing emoji and non-Latin text, then decodes it to check that nothing was lost.

## Project structure

```text
src/main/java/.../controller/TaskController.java   API endpoints and QR generation
src/main/java/.../config/TaskConfiguration.java    Image response setup
src/main/resources/static/                         Web page (HTML, CSS, JavaScript)
src/main/resources/application.properties          App name and port
src/test/java/                                     Tests
```

Spring Boot serves the web page itself, so there is no separate frontend to build or deploy.

## Built with

- [Spring Boot 3.3](https://spring.io/projects/spring-boot) for the web server and API
- [ZXing](https://github.com/zxing/zxing) for QR code generation
- [JUnit 5](https://junit.org/) and MockMvc for tests
- Plain HTML, CSS and JavaScript for the web page

## Roadmap

- [x] QR code API with validation
- [x] Automated tests
- [x] Web page
- [ ] Docker image
- [ ] GitHub Actions pipeline to test, scan and publish the image
- [ ] Kubernetes deployment
- [ ] Prometheus and Grafana monitoring
- [ ] Load testing with published results
- [ ] Redis caching and rate limiting

## Author

**Nii Amatey Tagoe**: [GitHub](https://github.com/mrNiiAmatey) · [LinkedIn](https://www.linkedin.com/in/mrarmahtey/)
