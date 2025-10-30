package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;

public class ProductoMenuTest {
    
    private ProductoMenu producto1;
    private ProductoMenu producto2;
    private ProductoMenu producto3;
    
    @BeforeEach
    void setUp() throws Exception {
        producto1 = new ProductoMenu("corral", 14000);
        producto2 = new ProductoMenu("papas medianas", 5500);
        producto3 = new ProductoMenu("agua cristal sin gas", 5000);
    }
    
    @Test
    void testGetNombre() {
        assertEquals("corral", producto1.getNombre(), "El nombre del producto no es el esperado");
        assertEquals("papas medianas", producto2.getNombre(), "El nombre del producto no es el esperado");
        assertEquals("agua cristal sin gas", producto3.getNombre(), "El nombre del producto no es el esperado");
    }
    
    @Test
    void testGetPrecio() {
        assertEquals(14000, producto1.getPrecio(), "El precio del producto no es el esperado");
        assertEquals(5500, producto2.getPrecio(), "El precio del producto no es el esperado");
        assertEquals(5000, producto3.getPrecio(), "El precio del producto no es el esperado");
    }
    
    @Test
    void testGenerarTextoFactura() {
        String factura1 = producto1.generarTextoFactura();
        
        assertTrue(factura1.contains("corral"), "La factura debe contener el nombre del producto");
        
        assertTrue(factura1.contains("14000"), "La factura debe contener el precio del producto");
        
        String esperado = "corral\n            14000\n";
        assertEquals(esperado, factura1, "El formato de la factura no es el esperado");
    }
    
    @Test
    void testGenerarTextoFacturaProducto2() {
        String factura2 = producto2.generarTextoFactura();
        String esperado = "papas medianas\n            5500\n";
        assertEquals(esperado, factura2, "El formato de la factura no es el esperado");
    }
    
    @Test
    void testProductoConPrecioCero() {
        ProductoMenu productoGratis = new ProductoMenu("promocion", 0);
        assertEquals(0, productoGratis.getPrecio(), "El precio debe ser 0");
        
        String factura = productoGratis.generarTextoFactura();
        assertTrue(factura.contains("0"), "La factura debe mostrar el precio 0");
    }
}