# 4. Temperatura: creatividad vs. fiabilidad — Entrega

**Objetivo:** Observar cómo el parámetro de temperatura afecta a la consistencia y a la calidad del código generado.
**Herramienta:** Google AI Studio, modelo Gemma 4 (deslizador "Temperature").
**Prompt (idéntico en las 9 ejecuciones):** *"Implementa el patrón de diseño Observer en Java para notificar a múltiples suscriptores cuando cambia el precio de un producto."*


---

## 1. Rúbrica (1–5)

| Nota | Corrección funcional | Legibilidad y convenciones Java | Creatividad en la estructura |
|---|---|---|---|
| 1 | No compila o no implementa Observer | Nombres confusos, sin convenciones | Copia literal del esquema típico |
| 3 | Compila y funciona, con carencias | Convenciones correctas, algo de desorden | Variación menor útil |
| 5 | Compila, Observer completo y con `main` de prueba | Convenciones impecables, orden y Javadoc | Solución no estándar pero válida |

## 2. Puntuaciones por ejecución

| Temp. | Ej. | Corrección | Legibilidad | Creatividad | Justificación |
|---|---|---|---|---|---|
| 0.0 | 1 | 5 | 4 | 1 | Compila y ejecuta bien. Esquema típico (`registerObserver`/`removeObserver`, Email/SMS/Mobile). Sin Javadoc. |
| 0.0 | 2 | 5 | 4 | 1 | Compila y ejecuta bien. Igual que la 1 pero con `attach`/`detach` y un mensaje al suscribir. |
| 0.0 | 3 | 5 | 4 | 1 | Compila y ejecuta bien. Prácticamente igual que la 1 (mismas clases y salida). |
| 0.7 | 1 | 5 | 4 | 1 | Compila y ejecuta bien. Mismo esquema típico con nombres distintos (`SMSService`, `MobileAppDashboard`). |
| 0.7 | 2 | 5 | 4 | 3 | Compila y ejecuta bien. Observadores con estado propio (`Customer(name)`) y un `PriceLogger`: variación menor útil. |
| 0.7 | 3 | 2 | 3 | 1 | **No compila tal cual**: respuesta en 5 bloques y los `import` quedan después de la interfaz `Observer`, no al principio del archivo. Arreglo de 2 líneas. Esquema típico. |
| 1.2 | 1 | 5 | 4 | 2 | Compila y ejecuta bien. `setPrice` muestra el precio anterior y el nuevo. Resto típico. |
| 1.2 | 2 | 5 | 4 | 3 | Compila y ejecuta bien. `WarehouseSystem` con lógica propia (alerta si el precio es menor de 10): variación útil. |
| 1.2 | 3 | 2 | 3 | 1 | **No compila tal cual**: mismo fallo de `import` fuera de lugar en la respuesta de 5 bloques. Esquema típico con emojis en los mensajes. |

## 3. Tabla de evaluación con medias (± desviación típica muestral, n = 3)

| Temperatura | Corrección | Legibilidad | Creatividad | Media global |
|---|---|---|---|---|
| **0.0** | 5,00 ± 0,00 | 4,00 ± 0,00 | 1,00 ± 0,00 | **3,33** |
| **0.7** | 4,00 ± 1,73 | 3,67 ± 0,58 | 1,67 ± 1,15 | **3,11** |
| **1.2** | 4,00 ± 1,73 | 3,67 ± 0,58 | 2,00 ± 1,00 | **3,22** |

## 4. Conclusión justificada

**Producción → temperatura 0.0.** Fue la única con desviación típica 0 en los tres criterios: las 3 ejecuciones compilaron, funcionaron a la primera y fueron casi idénticas entre sí. Para código de producción interesa precisamente eso: que el resultado sea reproducible y fiable. A 0.7 y 1.2 la corrección bajó de 5,00 a 4,00 y su desviación subió a 1,73, porque en cada una de esas temperaturas 1 de las 3 respuestas no compilaba tal cual.

**Explorar alternativas de diseño → temperatura 1.2.** Fue la que obtuvo la creatividad media más alta (2,00 frente a 1,00 a 0.0), con soluciones algo distintas como el `WarehouseSystem` con lógica condicional. La subida es real pero pequeña: ninguna de las 9 respuestas usó genéricos, lambdas ni `PropertyChangeSupport`. La mejora creativa tiene como coste una menor fiabilidad, y la media global casi no varía (3,33 / 3,11 / 3,22), de modo que la temperatura no mejora la calidad global, solo cambia el reparto entre consistencia y variedad.

**Matices:**
- Los dos fallos de compilación (0.7 nº3 y 1.2 nº3) se deben al formato de la respuesta (5 bloques con los `import` mal colocados), no a un error lógico del patrón. Pegando los `import` al principio del archivo funcionan.
- Con solo 3 ejecuciones por temperatura, una sola respuesta mueve mucho la media y la desviación, por lo que las diferencias entre 0.7 y 1.2 no son concluyentes.
