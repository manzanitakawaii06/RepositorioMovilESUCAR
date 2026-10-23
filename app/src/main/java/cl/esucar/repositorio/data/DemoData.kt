package cl.esucar.repositorio.data

object DemoData {
    val asignaturas = listOf(
        Asignatura(
            codigo = "ADM101",
            nombre = "Administración y Gestión en Seguridad Pública",
            docente = "Prof. Carolina Soto (demo)",
            unidades = listOf(
                UnidadTematica("ADM-U1", "Fundamentos de gestión pública", "Conceptos y funciones básicas de la administración pública."),
                UnidadTematica("ADM-U2", "Planificación institucional", "Objetivos, planificación y uso responsable de los recursos."),
                UnidadTematica("ADM-U3", "Procedimientos y mejora continua", "Revisión de procesos y oportunidades de mejora.")
            )
        ),
        Asignatura(
            codigo = "ETI102",
            nombre = "Ética y Responsabilidad Funcionaria",
            docente = "Prof. Felipe Morales (demo)",
            unidades = listOf(
                UnidadTematica("ETI-U1", "Principios éticos del servicio público", "Principios que orientan el actuar profesional."),
                UnidadTematica("ETI-U2", "Probidad, transparencia y responsabilidad", "Aplicación de principios a situaciones concretas.")
            )
        )
    )

    val materiales = listOf(
        MaterialEstudio(
            "ADM-M1", "Guía: ciclo de gestión pública", TipoMaterial.GUIA, "ADM101", "ADM-U1",
            "Etapas y conceptos iniciales de la gestión pública.",
            "GUÍA DE ESTUDIO\n\nObjetivo: reconocer las etapas generales del ciclo de gestión pública.\n\n1. Diagnóstico: identificar una necesidad o problema.\n2. Planificación: establecer objetivos, actividades y recursos.\n3. Ejecución: desarrollar las actividades planificadas.\n4. Seguimiento: revisar el avance y registrar evidencias.\n5. Evaluación: analizar resultados y proponer mejoras.\n\nActividad sugerida: piensa en un proceso institucional conocido e identifica un ejemplo para cada etapa."
        ),
        MaterialEstudio(
            "ADM-M2", "Lectura: rol de la administración pública", TipoMaterial.LECTURA, "ADM101", "ADM-U1",
            "Responsabilidad, servicio y organización pública.",
            "LECTURA DE APOYO\n\nLa administración pública organiza recursos, personas y procedimientos para cumplir funciones de interés general. Su trabajo requiere actuar conforme a las normas aplicables, registrar las decisiones y orientar la actividad al cumplimiento de los objetivos institucionales.\n\nAl estudiar este tema, distingue entre una función, un procedimiento y un resultado. Anota las ideas que necesites consultar con tu docente."
        ),
        MaterialEstudio(
            "ADM-M3", "Presentación: planificación institucional", TipoMaterial.PRESENTACION, "ADM101", "ADM-U2",
            "Elementos para formular objetivos y actividades.",
            "PRESENTACIÓN · RESUMEN\n\nUna planificación clara identifica: problema o necesidad, objetivo, actividades, responsables, recursos, plazos e indicadores de avance.\n\nLos objetivos deben expresarse de manera clara y permitir verificar si se alcanzaron. Las actividades deben ser coherentes con el objetivo y considerar los recursos disponibles.\n\nPregunta de repaso: ¿qué evidencia permitiría verificar el cumplimiento de un objetivo?"
        ),
        MaterialEstudio(
            "ADM-M4", "Video enlace: objetivos e indicadores", TipoMaterial.VIDEO, "ADM101", "ADM-U2",
            "Recurso audiovisual de ejemplo sobre planificación.",
            "VIDEO ENLACE · DEMOSTRACIÓN\n\nEste prototipo no está conectado a una plataforma institucional de videos. El recurso representa el lugar donde el docente incorporaría un enlace autorizado.\n\nMientras se configura el enlace, utiliza la presentación de planificación institucional como material de apoyo."
        ),
        MaterialEstudio(
            "ADM-M5", "Guía: análisis y mejora de procedimientos", TipoMaterial.GUIA, "ADM101", "ADM-U3",
            "Preguntas para identificar oportunidades de mejora.",
            "GUÍA DE ACTIVIDAD\n\n1. Describe el procedimiento que deseas revisar.\n2. Identifica su propósito y las personas que participan.\n3. Registra los pasos actuales y las dificultades observadas.\n4. Propón una mejora concreta y explica qué problema resolvería.\n5. Define cómo comprobarías si la mejora funcionó.\n\nLas propuestas deben respetar los procedimientos y autorizaciones que correspondan."
        ),
        MaterialEstudio(
            "ETI-M1", "Lectura: principios éticos del servicio", TipoMaterial.LECTURA, "ETI102", "ETI-U1",
            "Reflexión sobre el actuar profesional y el interés general.",
            "LECTURA DE APOYO\n\nEl actuar profesional debe considerar la responsabilidad, el respeto, la imparcialidad y el cumplimiento de las normas aplicables. Los principios éticos ayudan a analizar decisiones, especialmente cuando existen intereses en conflicto.\n\nPara estudiar, describe la situación, identifica a quiénes afecta, señala los principios relevantes y explica qué antecedentes adicionales sería necesario revisar antes de decidir."
        ),
        MaterialEstudio(
            "ETI-M2", "Presentación: probidad y transparencia", TipoMaterial.PRESENTACION, "ETI102", "ETI-U2",
            "Conceptos principales y situaciones de análisis.",
            "PRESENTACIÓN · RESUMEN\n\nLa probidad se relaciona con un actuar honesto y leal en el ejercicio de la función. La transparencia y el registro de actuaciones contribuyen a la rendición de cuentas, según las reglas aplicables.\n\nAl analizar un caso, identifica los hechos comprobables, los posibles conflictos de interés, las normas que deben consultarse y las vías institucionales correspondientes."
        ),
        MaterialEstudio(
            "ETI-M3", "Guía: análisis de situaciones éticas", TipoMaterial.GUIA, "ETI102", "ETI-U2",
            "Método breve para estudiar casos y fundamentar decisiones.",
            "GUÍA DE ANÁLISIS\n\nLee el caso y responde: ¿qué ocurrió?, ¿qué antecedentes están confirmados?, ¿quiénes podrían verse afectados?, ¿qué principios o reglas resultan pertinentes?, ¿qué información falta?, ¿qué alternativas existen y qué consecuencias tendría cada una?\n\nFundamenta tu respuesta usando el material de la asignatura y consulta al docente cuando exista una duda de interpretación."
        )
    )

    val consultasIniciales = listOf(
        ConsultaDocente(
            id = "CONS-DEMO-1",
            emisor = "María (estudiante demo)",
            receptor = "Prof. Carolina Soto (demo)",
            codigoAsignatura = "ADM101",
            idUnidad = "ADM-U1",
            idMaterial = "ADM-M1",
            asunto = "Consulta sobre las etapas del ciclo",
            contenido = "¿El seguimiento y la evaluación se consideran etapas distintas en esta guía?",
            fechaHora = "15/10/2026 09:15",
            respondida = true,
            respuesta = "Sí. El seguimiento revisa el avance durante la ejecución; la evaluación analiza los resultados y permite proponer mejoras.",
            fechaRespuesta = "15/10/2026 10:05"
        ),
        ConsultaDocente(
            id = "CONS-DEMO-2",
            emisor = "María (estudiante demo)",
            receptor = "Prof. Felipe Morales (demo)",
            codigoAsignatura = "ETI102",
            idUnidad = "ETI-U2",
            idMaterial = "ETI-M2",
            asunto = "Duda sobre la presentación",
            contenido = "¿Podría recomendar un ejemplo para relacionar probidad y transparencia?",
            fechaHora = "15/10/2026 11:20",
            respondida = false
        )
    )
}
