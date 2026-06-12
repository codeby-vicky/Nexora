let projectFiles = [];

/* =========================
   MODE SWITCH
========================= */
function switchMode(mode) {
    document.getElementById("chatPanel").classList.remove("active");
    document.getElementById("builderPanel").classList.remove("active");

    if (mode === "chat") {
        document.getElementById("chatPanel").classList.add("active");
    } else {
        document.getElementById("builderPanel").classList.add("active");
    }
}

/* =========================
   CHAT
========================= */
async function sendChat() {

    let input = document.getElementById("chatInput");
    let message = input.value;
    let complexity = document.getElementById("complexity").value;

    if (!message) return;

    appendMessage("USER", message);

    let res = await fetch("/chat/send", {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({
            message: message,
            complexity: complexity
        })
    });

    let data = await res.json();

    appendMessage("AI", data.content);

    input.value = "";
}

function appendMessage(role, text) {
    let box = document.getElementById("chatMessages");

    let div = document.createElement("div");
    div.innerText = role + ": " + text;

    box.appendChild(div);
    box.scrollTop = box.scrollHeight;
}

/* =========================
   PROJECT BUILDER
========================= */
async function generateProject() {

    let idea = document.getElementById("idea").value;
    let tech = document.getElementById("tech").value;
    let complexity = document.getElementById("builderComplexity").value;

    if (!idea) return;

    let res = await fetch("/api/generate", {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({
            userPrompt: idea,
            techStack: tech,
            complexity: complexity
        })
    });

    let data = await res.json();

    projectFiles = data.files || [];

    renderFileTree(projectFiles);
}

/* =========================
   FILE EXPLORER
========================= */
function renderFileTree(files) {

    let tree = document.getElementById("fileTree");
    tree.innerHTML = "";

    let structure = {};

    files.forEach(file => {
        let parts = file.path.split("/");
        let current = structure;

        parts.forEach((part, index) => {
            if (!current[part]) {
                current[part] = index === parts.length - 1 ? file : {};
            }
            current = current[part];
        });
    });

    buildTreeUI(structure, tree);
}

function buildTreeUI(node, parent) {

    Object.keys(node).forEach(key => {

        let item = document.createElement("div");

        if (node[key].content) {
            item.className = "file";
            item.innerText = "📄 " + key;

            item.onclick = () => openFile(node[key]);

            parent.appendChild(item);

        } else {
            item.className = "folder";
            item.innerText = "📁 " + key;

            let child = document.createElement("div");
            child.style.marginLeft = "10px";

            buildTreeUI(node[key], child);

            parent.appendChild(item);
            parent.appendChild(child);
        }
    });
}

/* =========================
   EDITOR
========================= */
function openFile(file) {
    document.getElementById("codeEditor").innerText = file.content;
}