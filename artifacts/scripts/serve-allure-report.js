const http = require("http");
const fs = require("fs");
const path = require("path");

const root = "D:/Ki2Nam4/Testing/producer-consumer-demo/target/allure-report";
const port = 8091;
const mime = {
  ".html": "text/html; charset=UTF-8",
  ".js": "application/javascript; charset=UTF-8",
  ".css": "text/css; charset=UTF-8",
  ".json": "application/json; charset=UTF-8",
  ".png": "image/png",
  ".jpg": "image/jpeg",
  ".jpeg": "image/jpeg",
  ".gif": "image/gif",
  ".svg": "image/svg+xml",
  ".ico": "image/x-icon"
};

http.createServer((req, res) => {
  const urlPath = decodeURIComponent(req.url.split("?")[0]);
  const relativePath = urlPath === "/" ? "index.html" : urlPath.replace(/^\//, "");
  const fullPath = path.resolve(root, relativePath);

  if (!fullPath.startsWith(path.resolve(root))) {
    res.writeHead(403);
    res.end("Forbidden");
    return;
  }

  fs.stat(fullPath, (err, stats) => {
    let target = fullPath;
    if (!err && stats.isDirectory()) {
      target = path.join(fullPath, "index.html");
    }

    fs.readFile(target, (readErr, data) => {
      if (readErr) {
        res.writeHead(404);
        res.end("Not Found");
        return;
      }

      res.writeHead(200, {
        "Content-Type": mime[path.extname(target).toLowerCase()] || "application/octet-stream"
      });
      res.end(data);
    });
  });
}).listen(port, "127.0.0.1", () => {
  console.log(`Allure server ready at http://127.0.0.1:${port}`);
});
