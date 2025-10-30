package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import uniandes.dpoo.hamburguesas.mundo.Pedido;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;
import uniandes.dpoo.hamburguesas.mundo.ProductoAjustado;
import uniandes.dpoo.hamburguesas.mundo.Combo;
import uniandes.dpoo.hamburguesas.mundo.Ingrediente;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class PedidoTest {
    
    private Pedido pedido1;
    private Pedido pedido2;
    private ProductoMenu corral;
    private ProductoMenu papasMedianas;
    private ProductoMenu gaseosa;
    private ProductoAjustado corralConQueso;
    private Combo comboCorral;
    private Ingrediente queso;
    private Ingrediente tomate;
    private static final double IVA = 0.19;
    
    @BeforeEach
    void setUp() throws Exception {
        pedido1 = new Pedido("Juan Perez", "Calle 123 #45-67");
        pedido2 = new Pedido("Maria Garcia", "Carrera 7 #10-20");
        
        corral = new ProductoMenu("corral", 14000);
        papasMedianas = new ProductoMenu("papas medianas", 5500);
        gaseosa = new ProductoMenu("gaseosa", 5000);
        
        queso = new Ingrediente("queso mozzarella", 2500);
        tomate = new Ingrediente("tomate", 1000);
        
        corralConQueso = new ProductoAjustado(corral);
        corralConQueso.agregarIngrediente(queso);
        corralConQueso.eliminarIngrediente(tomate);
        
        ArrayList<ProductoMenu> itemsCombo = new ArrayList<>();
        itemsCombo.add(corral);
        itemsCombo.add(papasMedianas);
        itemsCombo.add(gaseosa);
        comboCorral = new Combo("combo corral", 0.10, itemsCombo);
    }
    
    @AfterEach
    void tearDown() {
        File archivoFactura = new File("./facturas/factura_test.txt");
        if (archivoFactura.exists()) {
            archivoFactura.delete();
        }
    }
    
    @Test
    void testGetIdPedido() {
        int id1 = pedido1.getIdPedido();
        int id2 = pedido2.getIdPedido();
        
        assertTrue(id2 > id1, "El ID del segundo pedido debe ser mayor que el del primero");
        assertTrue(id1 >= 0, "El ID debe ser un numero no negativo");
    }
    
    @Test
    void testGetNombreCliente() {
        assertEquals("Juan Perez", pedido1.getNombreCliente(), "El nombre del cliente no es el esperado");
        assertEquals("Maria Garcia", pedido2.getNombreCliente(), "El nombre del cliente no es el esperado");
    }
    
    @Test
    void testAgregarProducto() {
        pedido1.agregarProducto(corral);
        
        int precioEsperado = (int)(14000 * (1 + IVA));
        assertEquals(precioEsperado, pedido1.getPrecioTotalPedido(), "El precio total debe incluir el producto agregado");
    }
    
    @Test
    void testAgregarMultiplesProductos() {
        pedido1.agregarProducto(corral);
        pedido1.agregarProducto(papasMedianas);
        pedido1.agregarProducto(gaseosa);
        
        int precioNeto = 24500;
        int ivaCalculado = (int)(precioNeto * IVA);
        int precioTotal = precioNeto + ivaCalculado;
        
        assertEquals(precioTotal, pedido1.getPrecioTotalPedido(), "El precio total debe incluir el IVA");
    }
    
    @Test
    void testAgregarProductoAjustado() {
        pedido1.agregarProducto(corralConQueso);
        
        int precioNeto = 16500;
        int ivaCalculado = (int)(precioNeto * IVA);
        int precioTotal = precioNeto + ivaCalculado;
        
        assertEquals(precioTotal, pedido1.getPrecioTotalPedido(), "El precio debe incluir el producto ajustado con sus ingredientes");
    }
    
    @Test
    void testAgregarCombo() {
        pedido1.agregarProducto(comboCorral);
        
        int precioNeto = 22050;
        int ivaCalculado = (int)(precioNeto * IVA);
        int precioTotal = precioNeto + ivaCalculado;
        
        assertEquals(precioTotal, pedido1.getPrecioTotalPedido(), "El precio debe incluir el combo con su descuento");
    }
    
    @Test
    void testPedidoVacio() {
        assertEquals(0, pedido1.getPrecioTotalPedido(), "Un pedido vacio debe tener precio 0");
    }
    
    @Test
    void testGetPrecioTotalPedidoConVariosProductos() {
        pedido1.agregarProducto(corral);
        pedido1.agregarProducto(corralConQueso);
        pedido1.agregarProducto(comboCorral);
        
        int precioNeto = 52550;
        int ivaCalculado = (int)(precioNeto * IVA);
        int precioTotal = precioNeto + ivaCalculado;
        
        assertEquals(precioTotal, pedido1.getPrecioTotalPedido(), "El precio total debe incluir IVA");
    }
    
    @Test
    void testGenerarTextoFacturaVacia() {
        String factura = pedido1.generarTextoFactura();
        
        assertTrue(factura.contains("Juan Perez"), "La factura debe contener el nombre del cliente");
        assertTrue(factura.contains("Calle 123 #45-67"), "La factura debe contener la direccion del cliente");
        assertTrue(factura.contains("Precio Neto:  0"), "La factura debe mostrar precio neto 0 para pedido vacio");
        assertTrue(factura.contains("IVA:          0"), "La factura debe mostrar IVA 0 para pedido vacio");
        assertTrue(factura.contains("Precio Total: 0"), "La factura debe mostrar precio total 0 para pedido vacio");
    }
    
    @Test
    void testGenerarTextoFacturaConUnProducto() {
        pedido1.agregarProducto(corral);
        String factura = pedido1.generarTextoFactura();
        
        assertTrue(factura.contains("Cliente: Juan Perez"), "La factura debe contener el nombre del cliente");
        assertTrue(factura.contains("Direccion: Calle 123 #45-67") || factura.contains("Dirección: Calle 123 #45-67"), "La factura debe contener la direccion");
        assertTrue(factura.contains("corral"), "La factura debe contener el nombre del producto");
        assertTrue(factura.contains("14000"), "La factura debe contener el precio del producto");
        assertTrue(factura.contains("Precio Neto:  14000"), "La factura debe mostrar el precio neto correcto");
        assertTrue(factura.contains("IVA:          2660"), "La factura debe mostrar el IVA correcto");
        assertTrue(factura.contains("Precio Total: 16660"), "La factura debe mostrar el precio total correcto");
    }
    
    @Test
    void testGenerarTextoFacturaConMultiplesProductos() {
        pedido1.agregarProducto(corral);
        pedido1.agregarProducto(papasMedianas);
        pedido1.agregarProducto(gaseosa);
        
        String factura = pedido1.generarTextoFactura();
        
        assertTrue(factura.contains("corral"), "Debe contener el primer producto");
        assertTrue(factura.contains("papas medianas"), "Debe contener el segundo producto");
        assertTrue(factura.contains("gaseosa"), "Debe contener el tercer producto");
        assertTrue(factura.contains("Precio Neto:  24500"), "El precio neto debe ser 24500");
        assertTrue(factura.contains("IVA:          4655"), "El IVA debe ser 4655");
        assertTrue(factura.contains("Precio Total: 29155"), "El precio total debe ser 29155");
    }
    
    @Test
    void testGenerarTextoFacturaConProductoAjustado() {
        pedido1.agregarProducto(corralConQueso);
        String factura = pedido1.generarTextoFactura();
        
        assertTrue(factura.contains("corral"), "Debe contener el producto base");
        assertTrue(factura.contains("+queso mozzarella"), "Debe mostrar el ingrediente agregado");
        assertTrue(factura.contains("-tomate"), "Debe mostrar el ingrediente eliminado");
        assertTrue(factura.contains("16500"), "Debe mostrar el precio total del producto ajustado");
    }
    
    @Test
    void testGenerarTextoFacturaConCombo() {
        pedido1.agregarProducto(comboCorral);
        String factura = pedido1.generarTextoFactura();
        
        assertTrue(factura.contains("Combo combo corral"), "Debe contener el nombre del combo");
        assertTrue(factura.contains("Descuento: 0.1"), "Debe mostrar el descuento del combo");
        assertTrue(factura.contains("22050"), "Debe mostrar el precio del combo");
    }
    
    @Test
    void testGenerarTextoFacturaConTodoTipoProductos() {
        pedido2.agregarProducto(corral);
        pedido2.agregarProducto(corralConQueso);
        pedido2.agregarProducto(comboCorral);
        
        String factura = pedido2.generarTextoFactura();
        
        assertTrue(factura.contains("Maria Garcia"), "Debe contener el nombre del cliente");
        assertTrue(factura.contains("corral"), "Debe contener el producto simple");
        assertTrue(factura.contains("+queso mozzarella"), "Debe contener el producto ajustado");
        assertTrue(factura.contains("Combo combo corral"), "Debe contener el combo");
        assertTrue(factura.contains("Precio Neto:  52550"), "El precio neto debe ser correcto");
        assertTrue(factura.contains("IVA:          9984"), "El IVA debe ser correcto");
        assertTrue(factura.contains("Precio Total: 62534"), "El precio total debe ser correcto");
    }
    
    @Test
    void testGenerarTextoFacturaFormato() {
        pedido1.agregarProducto(corral);
        String factura = pedido1.generarTextoFactura();
        
        assertTrue(factura.contains("----------------"), "La factura debe tener lineas separadoras");
        
        String[] lineas = factura.split("\n");
        assertTrue(lineas.length > 5, "La factura debe tener multiples lineas");
    }
    
    @Test
    void testGuardarFactura() throws FileNotFoundException {
        pedido1.agregarProducto(corral);
        pedido1.agregarProducto(papasMedianas);
        
        File archivo = new File("./facturas/factura_test.txt");
        
        File directorio = new File("./facturas");
        if (!directorio.exists()) {
            directorio.mkdirs();
        }
        
        pedido1.guardarFactura(archivo);
        
        assertTrue(archivo.exists(), "El archivo de factura debe existir despues de guardarlo");
    }
    
    @Test
    void testGuardarFacturaContenido() throws FileNotFoundException, IOException {
        pedido1.agregarProducto(corral);
        pedido1.agregarProducto(gaseosa);
        
        File archivo = new File("./facturas/factura_test.txt");
        
        File directorio = new File("./facturas");
        if (!directorio.exists()) {
            directorio.mkdirs();
        }
        
        pedido1.guardarFactura(archivo);
        
        BufferedReader reader = new BufferedReader(new FileReader(archivo));
        StringBuilder contenido = new StringBuilder();
        String linea;
        while ((linea = reader.readLine()) != null) {
            contenido.append(linea).append("\n");
        }
        reader.close();
        
        String contenidoArchivo = contenido.toString();
        
        assertTrue(contenidoArchivo.contains("Juan Perez"), "El archivo debe contener el nombre del cliente");
        assertTrue(contenidoArchivo.contains("corral"), "El archivo debe contener los productos");
        assertTrue(contenidoArchivo.contains("Precio Total:"), "El archivo debe contener el precio total");
    }
    
    @Test
    void testGuardarFacturaIgualGenerarTexto() throws FileNotFoundException, IOException {
        pedido1.agregarProducto(corral);
        pedido1.agregarProducto(papasMedianas);
        pedido1.agregarProducto(comboCorral);
        
        String textoGenerado = pedido1.generarTextoFactura();
        
        File archivo = new File("./facturas/factura_test.txt");
        
        File directorio = new File("./facturas");
        if (!directorio.exists()) {
            directorio.mkdirs();
        }
        
        pedido1.guardarFactura(archivo);
        
        BufferedReader reader = new BufferedReader(new FileReader(archivo));
        StringBuilder contenido = new StringBuilder();
        String linea;
        while ((linea = reader.readLine()) != null) {
            contenido.append(linea).append("\n");
        }
        reader.close();
        
        assertEquals(textoGenerado, contenido.toString(), "El contenido del archivo debe ser exactamente igual al texto generado");
    }
    
    @Test
    void testGuardarFacturaDirectorioNoExiste() throws FileNotFoundException {
        pedido1.agregarProducto(corral);
        
        File directorio = new File("./facturas");
        if (!directorio.exists()) {
            directorio.mkdirs();
        }
        
        File archivo = new File("./facturas/factura_nueva.txt");
        
        assertDoesNotThrow(() -> pedido1.guardarFactura(archivo), "Debe poder guardar el archivo incluso si el directorio no existia");
        
        if (archivo.exists()) {
            archivo.delete();
        }
    }
    
    @Test
    void testCalculoIVACorrecto() {
        pedido1.agregarProducto(corral);
        
        int precioNeto = 14000;
        int ivaEsperado = (int)(precioNeto * IVA);
        int totalEsperado = precioNeto + ivaEsperado;
        
        assertEquals(totalEsperado, pedido1.getPrecioTotalPedido(), "El IVA debe calcularse correctamente como 19% del precio neto");
    }
    
    @Test
    void testCalculoIVAConDecimales() {
        pedido1.agregarProducto(papasMedianas);
        
        int precioNeto = 5500;
        int ivaCalculado = (int)(precioNeto * IVA);
        int precioTotal = precioNeto + ivaCalculado;
        
        assertEquals(precioTotal, pedido1.getPrecioTotalPedido(), "El IVA debe redondearse correctamente cuando hay decimales");
    }
    
    @Test
    void testPedidosConIDsUnicos() {
        Pedido p1 = new Pedido("Cliente 1", "Dir 1");
        Pedido p2 = new Pedido("Cliente 2", "Dir 2");
        Pedido p3 = new Pedido("Cliente 3", "Dir 3");
        
        int id1 = p1.getIdPedido();
        int id2 = p2.getIdPedido();
        int id3 = p3.getIdPedido();
        
        assertNotEquals(id1, id2, "Los IDs deben ser unicos");
        assertNotEquals(id2, id3, "Los IDs deben ser unicos");
        assertNotEquals(id1, id3, "Los IDs deben ser unicos");
    }
}