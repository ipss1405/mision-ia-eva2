function mostrarLecturaNia({ fortaleza, prioridad, equilibrado, indicadores }) {
    const mensajeFortaleza = document.getElementById("perfilFortaleza");
    const mensajePrioridad = document.getElementById("perfilPrioridad");
    const medidos = indicadores.filter(i => i.porcentaje !== null).length;

    if (equilibrado) {
        mensajeFortaleza.textContent = medidos === indicadores.length
            ? "Perfil equilibrado. Alcanzaste el nivel máximo en los cinco indicadores de este diagnóstico."
            : "Alcanzaste el nivel máximo en las habilidades con evidencia.";
        mensajePrioridad.textContent = "No se detectó una prioridad de fortalecimiento en este diagnóstico.";
        return;
    }

    if (medidos > 1 && fortaleza.porcentaje === prioridad.porcentaje) {
        mensajeFortaleza.textContent = "Los indicadores con evidencia tienen el mismo resultado.";
        mensajePrioridad.textContent = `Puedes empezar por fortalecer ${prioridad.nombre} (${prioridad.porcentaje} %).`;
        return;
    }

    mensajeFortaleza.textContent = `Tu indicador más alto en este diagnóstico es ${fortaleza.nombre} (${fortaleza.porcentaje} %).`;
    mensajePrioridad.textContent = `Te sugiero empezar por fortalecer ${prioridad.nombre} (${prioridad.porcentaje} %).`;
}

function mostrarMarcadorPerfil({ respuestasCorrectas, respuestas, puntajeJuego, puntajeMaximo, mejorRacha }) {
    const formatoPuntos = new Intl.NumberFormat("es-CL", { useGrouping: true });
    document.getElementById("perfilAciertos").textContent = `${respuestasCorrectas} de ${respuestas.length}`;
    document.getElementById("perfilPuntaje").textContent = `${formatoPuntos.format(puntajeJuego)} / ${formatoPuntos.format(puntajeMaximo)}`;
    document.getElementById("perfilRacha").textContent = `x${mejorRacha}`;
}

function mostrarLogrosPerfil({ respuestasCorrectas, respuestas, indicadores }) {
    const total = respuestas.length;
    if (total === 0 || !Number.isInteger(respuestasCorrectas) ||
        respuestasCorrectas < 0 || respuestasCorrectas > total) {
        return;
    }

    const perfecto = respuestasCorrectas === total;
    const plata = respuestasCorrectas * 10 >= total * 7;
    const trofeo = perfecto ? "Oro" : plata ? "Plata" : "Bronce";
    const porcentaje = formatearPorcentajeGeneral(respuestasCorrectas, total);
    const tarjeta = document.getElementById("perfilTrofeo");
    tarjeta.dataset.trofeo = trofeo.toLowerCase();
    document.getElementById("perfilTrofeoNombre").textContent = `Trofeo de ${trofeo}`;
    document.getElementById("perfilTrofeoPorcentaje").textContent = `${porcentaje} %`;

    const verificacion = indicadores.find(indicador => indicador.id === "verificacion")?.porcentaje;
    const guardianes = [
        { nombre: "Pixel", desbloqueado: true, descripcion: "Te anima a explorar.",
            condicion: "Completa el diagnóstico para conseguirlo." },
        { nombre: "Lumi", desbloqueado: typeof verificacion === "number" && verificacion >= 70,
            descripcion: "Te invita a pensar con calma.",
            condicion: "Consíguela con un 70 % o más en Verificación de información." },
        { nombre: "Chispa", desbloqueado: perfecto, descripcion: "Te anima a seguir.",
            condicion: "Acierta en todas las misiones para conseguirla." }
    ];

    const coleccion = document.getElementById("perfilGuardianes");
    const detalle = document.getElementById("perfilGuardianDetalle");
    coleccion.innerHTML = guardianes.map(({ nombre, desbloqueado }) => {
        const id = nombre.toLowerCase();
        return `
            <li class="perfil-guardian ${desbloqueado ? "es-desbloqueado" : ""}" data-guardian="${id}">
                <button type="button" aria-controls="perfilGuardianDetalle" aria-expanded="false">
                    <img src="/img/${id}.webp" alt="" width="74" height="74">
                    <span class="perfil-guardian-sello" aria-hidden="true">${desbloqueado ? "✦" : "🔒"}</span>
                    <strong>${nombre}</strong>
                    <span class="perfil-guardian-estado">${desbloqueado ? "Desbloqueado" : "Por descubrir"}</span>
                </button>
            </li>
        `;
    }).join("");

    coleccion.querySelectorAll("button").forEach((boton, indice) => {
        const { nombre, descripcion, condicion } = guardianes[indice];
        boton.addEventListener("click", () => {
            const abrir = boton.getAttribute("aria-expanded") === "false";
            coleccion.querySelector('[aria-expanded="true"]')?.setAttribute("aria-expanded", "false");
            boton.setAttribute("aria-expanded", String(abrir));
            detalle.textContent = abrir ? `${nombre}. ${descripcion} ${condicion}` : "";
        });
    });


    tarjeta.hidden = false;
    document.getElementById("perfilColeccion").hidden = false;
}

async function iniciarPerfil() {
    const intentoId = leerIntentoActual();
    const resultado = await consultarResultadoIntento(intentoId);
    if (!resultado || intentoId !== leerIntentoActual()) {
        return;
    }

    const { indicadores } = resultado;
    const tarjetas = indicadores.map(({ id, nombre, porcentaje, nivel }) => `
        <li class="perfil-habilidad" data-habilidad="${id}">
            <h3>${nombre}</h3>
            <div class="perfil-indicador">
                ${porcentaje === null ? "" : `<strong>${porcentaje} %</strong>`}
                <span>${nivel}</span>
            </div>
            ${porcentaje === null ? "" : `<progress value="${porcentaje}" max="100" aria-hidden="true"></progress>`}
        </li>
    `).join("");

    document.getElementById("perfilColeccion").insertAdjacentHTML("beforebegin", tarjetas);

    mostrarLecturaNia(resultado);
    mostrarMarcadorPerfil(resultado);
    mostrarLogrosPerfil(resultado);
    if ("speechSynthesis" in window) {
        const botonVoz = document.getElementById("perfilEscucharNia");
        botonVoz.addEventListener("click", () => {
            const fortaleza = document.getElementById("perfilFortaleza").textContent;
            const prioridad = document.getElementById("perfilPrioridad").textContent;
            hablarNia(`${fortaleza} ${prioridad}`);
        });
        botonVoz.hidden = false;
    }
    document.getElementById("perfilSinResultados").hidden = true;
    document.getElementById("perfilResultados").hidden = false;
}

iniciarPerfil();
