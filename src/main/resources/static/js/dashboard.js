const token = localStorage.getItem("token");

if (!token) {
    window.location.href = "/login.html";
}

document.getElementById("userEmail").innerText =
    localStorage.getItem("email");

function logout() {

    localStorage.clear();

    window.location.href = "/login.html";
}

function switchPanel(panel) {

    document
        .querySelectorAll(".panel")
        .forEach(p => p.classList.remove("active"));

    if (panel === "chat") {
        document
            .getElementById("chatPanel")
            .classList.add("active");
    }

    if (panel === "builder") {
        document
            .getElementById("builderPanel")
            .classList.add("active");
    }
}

/* =========================
   CHAT
========================= */

async function sendChat() {

    const message =
        document.getElementById("chatInput").value;

    const complexity =
        document.getElementById("complexity").value;

    if (!message || message.trim() === "") {
        return;
    }

    try {

        const res = await fetch("/chat/send", {

            method: "POST",

            headers: {
                "Content-Type": "application/json",
                "Authorization": "Bearer " + token
            },

            body: JSON.stringify({
                message,
                complexity
            })
        });

        const responseText = await res.text();

        console.log("CHAT RESPONSE:");
        console.log(responseText);

        let data;

        try {
            data = JSON.parse(responseText);
        } catch (e) {

            data = {
                content:
                    "Invalid response received from server."
            };
        }

        const box =
            document.getElementById("chatMessages");

        box.innerHTML += `
            <div>
                <b>You:</b> ${message}
            </div>

            <div>
                <b>Nexora:</b> ${data.content || "No response"}
            </div>

            <hr>
        `;

        document.getElementById("chatInput").value = "";

    } catch (err) {

        console.error(err);

        const box =
            document.getElementById("chatMessages");

        box.innerHTML += `
            <div>
                <b>Nexora:</b>
                ❌ Unable to connect to backend.
            </div>
            <hr>
        `;
    }
}

/* =========================
   PROJECT BUILDER
========================= */

async function generateProject() {

    const idea =
        document.getElementById("idea").value;

    const tech =
        document.getElementById("tech").value;

    const complexity =
        document.getElementById("builderComplexity").value;

    const status =
        document.getElementById("generationStatus");

    if (!idea || idea.trim() === "") {
        status.innerHTML =
            "❌ Please enter a project idea";
        return;
    }

    status.innerHTML = `
        ⏳ Understanding Idea...<br>
        ⏳ Planning Architecture...<br>
        ⏳ Generating Files...
    `;

    try {

        const res = await fetch("/api/generate", {

            method: "POST",

            headers: {
                "Content-Type": "application/json",
                "Authorization": "Bearer " + token
            },

            body: JSON.stringify({
                userPrompt: idea,
                techStack: tech,
                complexity: complexity
            })
        });

        const responseText = await res.text();

        console.log("GENERATE RESPONSE:");
        console.log(responseText);

        let data;

        try {
            data = JSON.parse(responseText);
        } catch (e) {

            status.innerHTML = `
                ❌ Invalid JSON returned by backend
            `;

            console.error("JSON Parse Error");
            return;
        }

        if (data.status === "ERROR") {

            status.innerHTML = `
                ❌ ${data.message}
            `;

            return;
        }

        status.innerHTML = `
            ✅ Project Generated Successfully
        `;

        document
            .getElementById("buildLog")
            .innerHTML =
            JSON.stringify(data, null, 2);

    } catch (err) {

        console.error(err);

        status.innerHTML = `
            ❌ Backend connection failed
        `;
    }
}

setInterval(loadBuildStatus, 1000);

async function loadBuildStatus() {

    try {

        const res =
            await fetch("/api/status", {
                headers: {
                    "Authorization":
                        "Bearer " + token
                }
            });

        const data =
            await res.json();

        document
            .getElementById(
                "generationStatus"
            ).innerHTML = `

            <div class="status-card">

                <div class="status-title">
                    ${data.step}
                </div>

                <div class="progress-bar">

                    <div
                        class="progress-fill"
                        style="
                        width:${data.progress}%">
                    </div>

                </div>

                <div class="status-percent">
                    ${data.progress}%
                </div>

            </div>
        `;

    } catch (e) {
        console.log(e);
    }
}