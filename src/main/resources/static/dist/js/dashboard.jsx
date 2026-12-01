const API_URL = "http://localhost:8081";

async function cargarDashboard() {

    try {

        const respuesta = await fetch(
            API_URL + "/dashboard/resumen"
        );

        if (!respuesta.ok) {
            throw new Error(
                "Error HTTP: " + respuesta.status
            );
        }

        const datos = await respuesta.json();

        console.log("Datos del Dashboard:", datos);


        // ============================
        // PRODUCTOS
        // ============================

        document.getElementById("totalProductos").textContent =
            datos.totalProductos;


        // ============================
        // CLIENTES
        // ============================

        document.getElementById("totalClientes").textContent =
            datos.totalClientes;


        // ============================
        // VENTAS DEL DÍA
        // ============================

        const ventasHoy = Number(datos.ventasHoy || 0);

        document.getElementById("ventasHoy").textContent =
            "S/. " + ventasHoy.toFixed(2);


        // ============================
        // STOCK BAJO
        // ============================

        document.getElementById("productosStockBajo").textContent =
            datos.productosStockBajo;


    } catch (error) {

        console.error(
            "Error cargando el Dashboard:",
            error
        );

    }

}


// Ejecutar cuando termine de cargar la página
document.addEventListener(
    "DOMContentLoaded",
    cargarDashboard
);