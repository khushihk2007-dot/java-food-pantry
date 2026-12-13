// Playwright configuration for Smart Pantry frontend automated tests
const { defineConfig } = require("@playwright/test");
const path = require("path");

module.exports = defineConfig({
  testDir: "./smart-pantry/tests",
  timeout: 30000,
  retries: 0,
  reporter: [["list"]],
  use: {
    baseURL: "http://127.0.0.1:8085",
    channel: "chrome",
    headless: true,
    viewport: { width: 1280, height: 800 }
  },
  // Automatically serves ./smart-pantry/frontend if port 8085 is not already running
  webServer: {
    command: `python -m http.server 8085 --bind 127.0.0.1 --directory "${path.resolve(__dirname, "smart-pantry/frontend")}"`,
    url: "http://127.0.0.1:8085",
    reuseExistingServer: true,
    timeout: 15000
  }
});
