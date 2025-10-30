package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.mundo.*;
import uniandes.dpoo.hamburguesas.excepciones.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class RestauranteTest {
    
    private Restaurante restaurante;
    private File archivoIngredientes;
    private File archivoMenu; 
    private File archivoCombos;
    private File archivoIngredientesRepetidos;
    private File archivoMenuRepetido;
    private File archivoComboProductoFaltante;
    
    @BeforeEach
    void setUp() throws Exception {
        restaurante = new Restaurante();
        
        crearArchivosPruebaNormales();
        crearArchivosPruebaError();
        
        File carpetaFacturas = new File("./facturas");
        if (!carpetaFacturas.exists()) {
            carpetaFacturas.mkdirs();
        }
    }
    
    @AfterEach
    void tearDown() throws Exception {
        if (archivoIngredientes != null && archivoIngredientes.exists()) 
            archivoIngredientes.delete();
        if (archivoMenu != null && archivoMenu.exists()) 
            archivoMenu.delete();
        if (archivoCombos != null && archivoCombos.exists()) 
            archivoCombos.delete();
        if (archivoIngredientesRepetidos != null && archivoIngredientesRepetidos.exists()) 
            archivoIngredientesRepetidos.delete();
        if (archivoMenuRepetido != null && archivoMenuRepetido.exists()) 
            archivoMenuRepetido.delete();
        if (archivoComboProductoFaltante != null && archivoComboProductoFaltante.exists()) 
            archivoComboProductoFaltante.delete();
    }
    
    private void crearArchivosPruebaNormales() throws IOException {
        archivoIngredientes = new File("ingredientes_test.txt");
        try (FileWriter writer = new FileWriter(archivoIngredientes)) {
            writer.write("lechuga;1000\n");
            writer.write("tomate;1000\n");
            writer.write("cebolla;1000\n");
            writer.write("queso mozzarella;2500\n");
            writer.write("tocineta express;2500\n");
        }
        
        archivoMenu = new File("menu_test.txt");
        try (FileWriter writer = new FileWriter(archivoMenu)) {
            writer.write("corral;14000\n");
            writer.write("corral queso;16000\n");
            writer.write("papas medianas;5500\n");
            writer.write("gaseosa;5000\n");
        }
        
        archivoCombos = new File("combos_test.txt");
        try (FileWriter writer = new FileWriter(archivoCombos)) {
            writer.write("combo corral;10%;corral;papas medianas;gaseosa\n");
            writer.write("combo especial;15%;corral queso;papas medianas\n");
        }
    }
    
    private void crearArchivosPruebaError() throws IOException {
        archivoIngredientesRepetidos = new File("ingredientes_repetidos_test.txt");
        try (FileWriter writer = new FileWriter(archivoIngredientesRepetidos)) {
            writer.write("lechuga;1000\n");
            writer.write("tomate;1000\n");
            writer.write("lechuga;2000\n"); 
        }
        
        archivoMenuRepetido = new File("menu_repetido_test.txt");
        try (FileWriter writer = new FileWriter(archivoMenuRepetido)) {
            writer.write("corral;14000\n");
            writer.write("papas medianas;5500\n");
            writer.write("corral;15000\n"); // Repetido
        }
        
        archivoComboProductoFaltante = new File("combo_faltante_test.txt");
        try (FileWriter writer = new FileWriter(archivoComboProductoFaltante)) {
            writer.write("combo fantasma;10%;producto_inexistente;papas medianas\n");
        }
    }
    
    @Test
    void testCargarInformacionRestauranteConArchivosData() throws HamburguesaException, IOException {
        restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, archivoCombos);
        
        assertTrue(restaurante.getIngredientes().size() > 0, "Debe cargar ingredientes");
        assertTrue(restaurante.getMenuBase().size() > 0, "Debe cargar productos base");
        assertTrue(restaurante.getMenuCombos().size() > 0, "Debe cargar combos");
        
        ArrayList<Ingrediente> ingredientes = restaurante.getIngredientes();
        boolean encontradoLechuga = false;
        boolean encontradoQueso = false;
        for (Ingrediente ing : ingredientes) {
            if ("lechuga".equals(ing.getNombre())) {
                encontradoLechuga = true;
                assertEquals(1000, ing.getCostoAdicional());
            }
            if ("queso mozzarella".equals(ing.getNombre())) {
                encontradoQueso = true;
                assertEquals(2500, ing.getCostoAdicional());
            }
        }
        assertTrue(encontradoLechuga, "Debe contener lechuga");
        assertTrue(encontradoQueso, "Debe contener queso mozzarella");
        
        ArrayList<ProductoMenu> menuBase = restaurante.getMenuBase();
        boolean encontradoCorral = false;
        boolean encontradoPapas = false;
        for (ProductoMenu producto : menuBase) {
            if ("corral".equals(producto.getNombre())) {
                encontradoCorral = true;
                assertEquals(14000, producto.getPrecio());
            }
            if ("papas medianas".equals(producto.getNombre())) {
                encontradoPapas = true;
                assertEquals(5500, producto.getPrecio());
            }
        }
        assertTrue(encontradoCorral, "Debe contener corral");
        assertTrue(encontradoPapas, "Debe contener papas medianas");
        
        ArrayList<Combo> combos = restaurante.getMenuCombos();
        boolean encontradoComboCorral = false;
        for (Combo combo : combos) {
            if (combo.getNombre().contains("corral")) {
                encontradoComboCorral = true;
                assertTrue(combo.getPrecio() > 0, "El combo debe tener precio positivo");
                break;
            }
        }
        assertTrue(encontradoComboCorral, "Debe contener combo corral");
    }
    
    @Test
    void testCargarIngredientesRepetidosLanzaExcepcion() {
        assertThrows(IngredienteRepetidoException.class, () -> {
            restaurante.cargarInformacionRestaurante(archivoIngredientesRepetidos, archivoMenu, archivoCombos);
        }, "Debe lanzar excepción por ingrediente repetido");
    }
    
    @Test
    void testCargarProductosRepetidosLanzaExcepcion() {
        assertThrows(ProductoRepetidoException.class, () -> {
            restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenuRepetido, archivoCombos);
        }, "Debe lanzar excepción por producto repetido");
    }
    
    @Test
    void testCargarComboConProductoFaltanteLanzaExcepcion() {
        assertThrows(ProductoFaltanteException.class, () -> {
            restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, archivoComboProductoFaltante);
        }, "Debe lanzar excepción por producto faltante en combo");
    }
    
    @Test
    void testIniciarPedidoExitoso() throws HamburguesaException, IOException {
        restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, archivoCombos);
        
        restaurante.iniciarPedido("Juan Perez", "Calle 123 #45-67");
        
        assertNotNull(restaurante.getPedidoEnCurso(), "Debe haber un pedido en curso");
        assertEquals("Juan Perez", restaurante.getPedidoEnCurso().getNombreCliente());
    }
    
    @Test
    void testIniciarPedidoCuandoYaHayUnoLanzaExcepcion() throws HamburguesaException, IOException {
        restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, archivoCombos);
        restaurante.iniciarPedido("Cliente Uno", "Dirección Uno");
        
        YaHayUnPedidoEnCursoException exception = assertThrows(YaHayUnPedidoEnCursoException.class, () -> {
            restaurante.iniciarPedido("Cliente Dos", "Dirección Dos");
        }, "Debe lanzar excepción cuando ya hay pedido en curso");
        
        assertTrue(exception.getMessage().contains("Cliente Uno"));
        assertTrue(exception.getMessage().contains("Cliente Dos"));
    }
    
    @Test
    void testCerrarPedidoSinPedidoEnCursoLanzaExcepcion() {
        assertThrows(NoHayPedidoEnCursoException.class, () -> {
            restaurante.cerrarYGuardarPedido();
        }, "Debe lanzar excepción cuando no hay pedido en curso");
    }
    
    @Test
    void testCerrarYGuardarPedidoExitoso() throws HamburguesaException, IOException {
        restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, archivoCombos);
        restaurante.iniciarPedido("Maria Garcia", "Carrera 7 #10-20");
        
        Pedido pedido = restaurante.getPedidoEnCurso();
        if (!restaurante.getMenuBase().isEmpty()) {
            pedido.agregarProducto(restaurante.getMenuBase().get(0));
        }
        
        restaurante.cerrarYGuardarPedido();
        
        assertNull(restaurante.getPedidoEnCurso(), "No debe haber pedido en curso después de cerrar");
    }
    
    @Test
    void testGetPedidoEnCursoSinPedido() throws HamburguesaException, IOException {
        restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, archivoCombos);
        
        assertNull(restaurante.getPedidoEnCurso(), "Debe retornar null cuando no hay pedido en curso");
    }
    
    @Test
    void testGetPedidosInicialmenteVacio() throws HamburguesaException, IOException {
        restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, archivoCombos);
        
        assertTrue(restaurante.getPedidos().isEmpty(), "La lista de pedidos debe estar vacía inicialmente");
    }
    
    @Test
    void testFlujoCompletoRestauranteConProductosReales() throws HamburguesaException, IOException {
        restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, archivoCombos);
        
        restaurante.iniciarPedido("Carlos Rodriguez", "Avenida Siempre Viva 742");
        
        Pedido pedidoEnCurso = restaurante.getPedidoEnCurso();
        
        ProductoMenu corral = null;
        ProductoMenu papasMedianas = null;
        Combo comboEspecial = null;
        
        for (ProductoMenu producto : restaurante.getMenuBase()) {
            if ("corral".equals(producto.getNombre())) {
                corral = producto;
            }
            if ("papas medianas".equals(producto.getNombre())) {
                papasMedianas = producto;
            }
        }
        
        for (Combo combo : restaurante.getMenuCombos()) {
            if (combo.getNombre().contains("especial")) {
                comboEspecial = combo;
                break;
            }
        }
        
        if (corral != null) {
            pedidoEnCurso.agregarProducto(corral);
        }
        if (papasMedianas != null) {
            pedidoEnCurso.agregarProducto(papasMedianas);
        }
        if (comboEspecial != null) {
            pedidoEnCurso.agregarProducto(comboEspecial);
        }
        
        restaurante.cerrarYGuardarPedido();
        
        assertNull(restaurante.getPedidoEnCurso(), "No debe quedar pedido en curso");
    }
    
    @Test
    void testGetMenuBaseDespuesCargaData() throws HamburguesaException, IOException {
        restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, archivoCombos);
        
        ArrayList<ProductoMenu> menuBase = restaurante.getMenuBase();
        
        assertFalse(menuBase.isEmpty(), "El menú base no debe estar vacío después de cargar data");
        
        for (ProductoMenu producto : menuBase) {
            assertNotNull(producto.getNombre(), "Cada producto debe tener nombre");
            assertTrue(producto.getPrecio() >= 0, "Cada producto debe tener precio no negativo");
        }
    }
    
    @Test
    void testGetMenuCombosDespuesCargaData() throws HamburguesaException, IOException {
        restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, archivoCombos);
        
        ArrayList<Combo> combos = restaurante.getMenuCombos();
        
        assertFalse(combos.isEmpty(), "Los combos no deben estar vacíos después de cargar data");
        
        for (Combo combo : combos) {
            assertNotNull(combo.getNombre(), "Cada combo debe tener nombre");
            assertTrue(combo.getPrecio() >= 0, "Cada combo debe tener precio no negativo");
        }
    }
    
    @Test
    void testGetIngredientesDespuesCargaData() throws HamburguesaException, IOException {
        restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, archivoCombos);
        
        ArrayList<Ingrediente> ingredientes = restaurante.getIngredientes();
        
        assertFalse(ingredientes.isEmpty(), "Los ingredientes no deben estar vacíos después de cargar data");
        
        for (Ingrediente ing : ingredientes) {
            assertNotNull(ing.getNombre(), "Cada ingrediente debe tener nombre");
            assertTrue(ing.getCostoAdicional() >= 0, "Cada ingrediente debe tener costo no negativo");
        }
    }
    
    @Test
    void testMultiplesPedidosSecuenciales() throws HamburguesaException, IOException {
        restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, archivoCombos);
        
        restaurante.iniciarPedido("Ana Lopez", "Calle 80 #10-15");
        if (!restaurante.getMenuBase().isEmpty()) {
            restaurante.getPedidoEnCurso().agregarProducto(restaurante.getMenuBase().get(0));
        }
        restaurante.cerrarYGuardarPedido();
        
        restaurante.iniciarPedido("Pedro Ramirez", "Avenida 30 #45-60");
        if (restaurante.getMenuBase().size() > 1) {
            restaurante.getPedidoEnCurso().agregarProducto(restaurante.getMenuBase().get(1));
        }
        restaurante.cerrarYGuardarPedido();
        
        
        assertNull(restaurante.getPedidoEnCurso(), "No debe haber pedido en curso después de cerrar ambos");
    }
    
    @Test
    void testPedidoConProductoAjustadoDesdeRestaurante() throws HamburguesaException, IOException {
        restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, archivoCombos);
        restaurante.iniciarPedido("Laura Morales", "Transversal 15 #20-25");
        
        ProductoMenu productoBase = null;
        Ingrediente ingredienteAgregar = null;
        Ingrediente ingredienteEliminar = null;
        
        for (ProductoMenu producto : restaurante.getMenuBase()) {
            if ("corral".equals(producto.getNombre())) {
                productoBase = producto;
                break;
            }
        }
        
        for (Ingrediente ing : restaurante.getIngredientes()) {
            if ("queso mozzarella".equals(ing.getNombre())) {
                ingredienteAgregar = ing;
            }
            if ("cebolla".equals(ing.getNombre())) {
                ingredienteEliminar = ing;
            }
        }
        
        if (productoBase != null) {
            ProductoAjustado productoAjustado = new ProductoAjustado(productoBase);
            if (ingredienteAgregar != null) {
                productoAjustado.agregarIngrediente(ingredienteAgregar);
            }
            if (ingredienteEliminar != null) {
                productoAjustado.eliminarIngrediente(ingredienteEliminar);
            }
            
            restaurante.getPedidoEnCurso().agregarProducto(productoAjustado);
        }
        
        assertNotNull(restaurante.getPedidoEnCurso(), "Debe haber pedido en curso");
        assertTrue(restaurante.getPedidoEnCurso().getPrecioTotalPedido() > 0, 
                  "El pedido con producto ajustado debe tener precio positivo");
        
        restaurante.cerrarYGuardarPedido();
    }
    
    @Test
    void testRestauranteReiniciaCorrectamente() throws HamburguesaException, IOException {
        restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, archivoCombos);
        restaurante.iniciarPedido("Cliente Temporal", "Dir Temp");
        restaurante.cerrarYGuardarPedido();
        
        Restaurante nuevoRestaurante = new Restaurante();
        nuevoRestaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, archivoCombos);
        
        assertNull(nuevoRestaurante.getPedidoEnCurso(), "El nuevo restaurante no debe tener pedido en curso");
        assertTrue(nuevoRestaurante.getPedidos().isEmpty(), "El nuevo restaurante no debe tener pedidos históricos");
        assertFalse(nuevoRestaurante.getMenuBase().isEmpty(), "Debe tener menú cargado");
    }
}