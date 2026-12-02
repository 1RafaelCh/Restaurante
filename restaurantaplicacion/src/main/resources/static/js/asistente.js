// =====================================
// BOTÓN ABRIR / CERRAR CHAT
// =====================================

const btnAsistente =
    document.getElementById("btn-asistente");

const chatContainer =
    document.getElementById("chat-container");

btnAsistente.addEventListener("click", () => {

    if (chatContainer.style.display === "block") {

        chatContainer.style.display = "none";

    } else {

        chatContainer.style.display = "block";

    }

});

// =====================================
// CONSULTAR ASISTENTE
// =====================================

async function consultarAsistente() {

    const input =
        document.getElementById("pregunta");

    const mensajes =
        document.getElementById("chat-mensajes");

    const pregunta =
        input.value.trim();

    if (!pregunta) return;

    // Mensaje usuario
    mensajes.innerHTML += `
        <div class="mensaje usuario">
            ${pregunta}
        </div>
    `;

    // SCROLL AUTOMÁTICO
    mensajes.scrollTop =
        mensajes.scrollHeight;

    input.value = "";

    try {

        const response =
            await fetch("/api/asistente", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({
                    pregunta: pregunta
                })

            });

        const data =
            await response.json();

        // Respuesta del asistente
        mensajes.innerHTML += `
            <div class="mensaje bot">
                ${data.respuesta}
            </div>
        `;

        // SCROLL AUTOMÁTICO
        mensajes.scrollTop =
            mensajes.scrollHeight;

    } catch (error) {

        mensajes.innerHTML += `
            <div class="mensaje bot">
                Ocurrió un error al procesar la consulta.
            </div>
        `;

        mensajes.scrollTop =
            mensajes.scrollHeight;
    }
}

// =====================================
// LIMPIAR CHAT
// =====================================

function limpiarChat() {

    document.getElementById(
        "chat-mensajes"
    ).innerHTML = `
        <div class="mensaje bot">
            Conversación reiniciada.
        </div>
    `;

}