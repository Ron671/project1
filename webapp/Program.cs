using System.Net;

var builder = WebApplication.CreateBuilder(args);
var app = builder.Build();

var version = WebUtility.HtmlEncode(Environment.GetEnvironmentVariable("APP_VERSION") ?? "local");

app.MapGet("/", () => Results.Content($$"""
    <!DOCTYPE html>
    <html lang="he" dir="rtl">
    <head>
      <meta charset="utf-8">
      <meta name="viewport" content="width=device-width, initial-scale=1">
      <title>WebApp</title>
      <style>
        body { font-family: system-ui, sans-serif; max-width: 40rem; margin: 4rem auto; padding: 0 1rem; }
      </style>
    </head>
    <body>
      <h1>האתר באוויר</h1>
      <p>אפליקציית ‎.NET שנבנתה ונפרסה על ידי Jenkins.</p>
      <p>גרסה: <bdi>{{version}}</bdi></p>
    </body>
    </html>
    """, "text/html; charset=utf-8"));

app.MapGet("/healthz", () => "ok");
app.MapGet("/version", () => version);

app.Run();
