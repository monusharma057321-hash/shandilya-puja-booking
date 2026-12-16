const API = "https://api.navamsha.in/api/v1/panchang/";

const ALLOWED = new Set([
  "full",
  "choghadiya",
  "hora",
  "inauspicious-periods",
  "abhijit-muhurat",
  "sun-times"
]);

const cors = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
  "Access-Control-Allow-Headers": "Content-Type",
  "Content-Type": "application/json; charset=utf-8"
};

export default {
  async fetch(request, env) {
    if (request.method === "OPTIONS") {
      return new Response(null, {headers: cors});
    }

    if (request.method !== "POST") {
      return new Response(JSON.stringify({error: "POST required"}), {
        status: 405, headers: cors
      });
    }

    const url = new URL(request.url);
    const match = url.pathname.match(/^\/panchang\/([a-z-]+)$/);
    if (!match || !ALLOWED.has(match[1])) {
      return new Response(JSON.stringify({error: "Unknown Panchang endpoint"}), {
        status: 404, headers: cors
      });
    }

    if (!env.NAVAMSHA_API_KEY) {
      return new Response(JSON.stringify({error: "Panchang service not configured"}), {
        status: 503, headers: cors
      });
    }

    try {
      const body = await request.json();
      const response = await fetch(API + match[1], {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "X-API-Key": env.NAVAMSHA_API_KEY
        },
        body: JSON.stringify(body)
      });

      const result = await response.text();
      return new Response(result, {
        status: response.status,
        headers: cors
      });
    } catch (error) {
      return new Response(JSON.stringify({error: "Panchang request failed"}), {
        status: 502, headers: cors
      });
    }
  }
};
