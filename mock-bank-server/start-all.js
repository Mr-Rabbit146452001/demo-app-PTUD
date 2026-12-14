const { spawn } = require("child_process");
const http = require("http");
const path = require("path");

const PORT = Number(process.env.PORT || 3001);
const SERVER_DIR = __dirname;
const SERVER_ENTRY = path.join(SERVER_DIR, "server.js");

let serverProc = null;
let ngrokProc = null;
let shuttingDown = false;

function httpGetJson(url, timeoutMs = 2000) {
  return new Promise((resolve, reject) => {
    const req = http.get(url, { timeout: timeoutMs }, (res) => {
      let raw = "";
      res.on("data", (chunk) => {
        raw += chunk;
      });
      res.on("end", () => {
        try {
          resolve(JSON.parse(raw));
        } catch (err) {
          reject(err);
        }
      });
    });
    req.on("timeout", () => {
      req.destroy(new Error("Request timeout"));
    });
    req.on("error", reject);
  });
}

function delay(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

async function waitForHealth(maxWaitMs = 10000) {
  const deadline = Date.now() + maxWaitMs;
  while (Date.now() < deadline && !shuttingDown) {
    try {
      const data = await httpGetJson(`http://127.0.0.1:${PORT}/health`, 1500);
      if (data && data.status === "ok") {
        return data;
      }
    } catch (_) {
      // retry
    }
    await delay(300);
  }
  return null;
}

async function waitForNgrokUrl(maxWaitMs = 15000) {
  const deadline = Date.now() + maxWaitMs;
  while (Date.now() < deadline && !shuttingDown) {
    try {
      const data = await httpGetJson("http://127.0.0.1:4040/api/tunnels", 1500);
      const tunnels = Array.isArray(data?.tunnels) ? data.tunnels : [];
      const httpsTunnel = tunnels.find(
        (t) => typeof t?.public_url === "string" && t.public_url.startsWith("https://")
      );
      if (httpsTunnel) {
        return httpsTunnel.public_url;
      }
    } catch (_) {
      // retry
    }
    await delay(500);
  }
  return null;
}

function killProcessTree(proc) {
  if (!proc || proc.killed || !proc.pid) return;
  if (process.platform === "win32") {
    try {
      spawn("taskkill", ["/PID", String(proc.pid), "/T", "/F"], { stdio: "ignore" });
    } catch (_) {
      proc.kill();
    }
  } else {
    try {
      proc.kill("SIGTERM");
    } catch (_) {
      // ignore
    }
  }
}

function shutdown(exitCode = 0) {
  if (shuttingDown) return;
  shuttingDown = true;
  console.log("\n[Launcher] Dang tat MockBank + MoMo Sandbox Server va Ngrok...");
  killProcessTree(ngrokProc);
  killProcessTree(serverProc);
  setTimeout(() => process.exit(exitCode), 500);
}

process.on("SIGINT", () => shutdown(0));
process.on("SIGTERM", () => shutdown(0));

async function main() {
  console.log("====================================================");
  console.log("  SPENDLY UNIFIED LAUNCHER: MOCKBANK + MOMO + NGROK");
  console.log("====================================================");
  console.log(`[1/2] Khoi dong MockBank + MoMo Sandbox Server (port ${PORT})...`);

  serverProc = spawn(process.execPath, [SERVER_ENTRY], {
    cwd: SERVER_DIR,
    stdio: "inherit",
    env: process.env,
  });

  serverProc.on("exit", (code) => {
    if (!shuttingDown) {
      console.error(`[Launcher] MockBank Server da dung (exit code ${code ?? 0}).`);
      shutdown(code || 0);
    }
  });

  const health = await waitForHealth(10000);
  if (!health) {
    console.error(`[Launcher] Khong ket noi duoc http://127.0.0.1:${PORT}/health.`);
    shutdown(1);
    return;
  }

  console.log(`[2/2] Khoi dong Ngrok HTTPS Tunnel (port ${PORT})...`);
  ngrokProc = spawn("ngrok", ["http", String(PORT)], {
    cwd: SERVER_DIR,
    shell: process.platform === "win32",
    stdio: ["ignore", "ignore", "pipe"],
  });

  ngrokProc.stderr.on("data", (chunk) => {
    const text = chunk.toString().trim();
    if (text) console.error(`[Ngrok] ${text}`);
  });

  ngrokProc.on("exit", (code) => {
    if (!shuttingDown) {
      console.error(`[Launcher] Ngrok da dung (exit code ${code ?? 0}).`);
    }
  });

  const publicUrl = await waitForNgrokUrl(15000);
  console.log("\n====================================================");
  console.log("  HE THONG MOCKBANK + MOMO SANDBOX DA SAN SANG!");
  console.log(`  - Local Dashboard   : http://127.0.0.1:${PORT}/`);
  if (publicUrl) {
    console.log(`  - Public Ngrok URL  : ${publicUrl}/`);
    console.log(`  - MoMo IPN Webhook  : ${publicUrl}/api/momo/ipn`);
    console.log("  - Ngrok Inspector   : http://127.0.0.1:4040");
  } else {
    console.log("  - Canh bao: Chua lay duoc link Ngrok (kiem tra ngrok authtoken / http://127.0.0.1:4040)");
  }
  console.log("  Nhan Ctrl+C de tat dong thoi ca Server va Ngrok.");
  console.log("====================================================\n");
}

main().catch((err) => {
  console.error("[Launcher] Loi khoi dong:", err);
  shutdown(1);
});
