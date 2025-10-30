package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uniandes.dpoo.hamburguesas.mundo.Combo;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;
import java.util.ArrayList;

public class ComboTest {
    
    private Combo combo1;
    private Combo combo2;
    private Combo combo3;
    private Combo combo4;
    private ProductoMenu corral;
    private ProductoMenu papasMedianas;
    private ProductoMenu gaseosa;
    private ProductoMenu corralQueso;
    private ProductoMenu papasGrandes;
    private ProductoMenu todoterreno;
    private ProductoMenu especial;
    
    @BeforeEach
    void setUp() throws Exception {
        corral = new ProductoMenu("corral", 14000);
        corralQueso = new ProductoMenu("corral queso", 16000);
        papasMedianas = new ProductoMenu("papas medianas", 5500);
        papasGrandes = new ProductoMenu("papas grandes", 6900);
        gaseosa = new ProductoMenu("gaseosa", 5000);
        todoterreno = new ProductoMenu("todoterreno", 25000);
        especial = new ProductoMenu("especial", 24000);
        
        ArrayList<ProductoMenu> itemsCombo1 = new ArrayList<>();
        itemsCombo1.add(corral);
        itemsCombo1.add(papasMedianas);
        itemsCombo1.add(gaseosa);
        combo1 = new Combo("combo corral", 0.10, itemsCombo1);
        
        ArrayList<ProductoMenu> itemsCombo2 = new ArrayList<>();
        itemsCombo2.add(corralQueso);
        itemsCombo2.add(papasMedianas);
        itemsCombo2.add(gaseosa);
        combo2 = new Combo("combo corral queso", 0.10, itemsCombo2);
        
        ArrayList<ProductoMenu> itemsCombo3 = new ArrayList<>();
        itemsCombo3.add(todoterreno);
        itemsCombo3.add(papasGrandes);
        itemsCombo3.add(gaseosa);
        combo3 = new Combo("combo todoterreno", 0.07, itemsCombo3);
        
        ArrayList<ProductoMenu> itemsCombo4 = new ArrayList<>();
        itemsCombo4.add(especial);
        itemsCombo4.add(papasMedianas);
        itemsCombo4.add(gaseosa);
        combo4 = new Combo("combo especial", 0.095, itemsCombo4);
    }
    
    @Test
    void testGetNombre() {
        assertEquals("combo corral", combo1.getNombre(), 
            "El nombre del combo no es el esperado");
        assertEquals("combo corral queso", combo2.getNombre(), 
            "El nombre del combo no es el esperado");
        assertEquals("combo todoterreno", combo3.getNombre(), 
            "El nombre del combo no es el esperado");
        assertEquals("combo especial", combo4.getNombre(), 
            "El nombre del combo no es el esperado");
    }
    
    @Test
    void testGetPrecioCombo10PorCiento() {
        assertEquals(22050, combo1.getPrecio(), "El precio del combo con 10% descuento no es correcto");
    }
    
    @Test
    void testGetPrecioCombo7PorCiento() {
        assertEquals(34317, combo3.getPrecio(), "El precio del combo con 7% descuento no es correcto");
    }
    
    @Test
    void testGetPrecioCombo9Punto5PorCiento() {
        assertEquals(31222, combo4.getPrecio(), "El precio del combo con 9.5% descuento no es correcto");
    }
    
    @Test
    void testGetPrecioComboConDiferentesProductos() {
        assertEquals(23850, combo2.getPrecio(), "El precio del combo corral queso no es correcto");
    }
    
    @Test
    void testGetPrecioComboSinDescuento() {
        ArrayList<ProductoMenu> items = new ArrayList<>();
        items.add(corral);
        items.add(gaseosa);
        Combo comboSinDescuento = new Combo("combo sin descuento", 0.0, items);
        
        assertEquals(19000, comboSinDescuento.getPrecio(), "Un combo sin descuento debe costar la suma de sus productos");
    }
    
    @Test
    void testGetPrecioComboDescuentoCompleto() {
        ArrayList<ProductoMenu> items = new ArrayList<>();
        items.add(corral);
        Combo comboGratis = new Combo("combo gratis", 1.0, items);
        
        assertEquals(0, comboGratis.getPrecio(), "Un combo con 100% descuento debe costar 0");
    }
    
    @Test
    void testGetPrecioComboConUnSoloProducto() {
        ArrayList<ProductoMenu> items = new ArrayList<>();
        items.add(corral);
        Combo comboSimple = new Combo("combo simple", 0.10, items);
        
        assertEquals(12600, comboSimple.getPrecio(), "El combo con un solo producto debe aplicar el descuento correctamente");
    }
    
    @Test
    void testGetPrecioComboConMuchosProductos() {
        ArrayList<ProductoMenu> items = new ArrayList<>();
        items.add(corral);           
        items.add(papasMedianas);    
        items.add(papasGrandes);     
        items.add(gaseosa);          
        items.add(especial);         
        
        Combo comboGrande = new Combo("combo grande", 0.15, items);
        assertEquals(47090, comboGrande.getPrecio(), "El combo con muchos productos debe calcular correctamente");
    }
    
    @Test
    void testGenerarTextoFactura() {
        String factura = combo1.generarTextoFactura();
        
        assertTrue(factura.contains("Combo combo corral"), "La factura debe contener 'Combo' y el nombre");
        assertTrue(factura.contains("Descuento: 0.1"), "La factura debe mostrar el descuento");
        assertTrue(factura.contains("22050"), "La factura debe contener el precio con descuento");
    }
    
    @Test
    void testGenerarTextoFacturaCombo2() {
        String factura = combo2.generarTextoFactura();
        
        assertTrue(factura.contains("combo corral queso"), "La factura debe contener el nombre del combo");
        assertTrue(factura.contains("23850"), "La factura debe contener el precio correcto");
    }
    
    @Test
    void testGenerarTextoFacturaCombo3() {
        String factura = combo3.generarTextoFactura();
        
        assertTrue(factura.contains("Descuento: 0.07"), "La factura debe mostrar el descuento correcto");
        assertTrue(factura.contains("34317"), "La factura debe contener el precio correcto");
    }
    
    @Test
    void testGenerarTextoFacturaCombo4() {
        String factura = combo4.generarTextoFactura();
        
        assertTrue(factura.contains("Descuento: 0.095"), "La factura debe mostrar el descuento de 9.5%");
        assertTrue(factura.contains("31222"), "La factura debe contener el precio correcto");
    }
    
    @Test
    void testGenerarTextoFacturaFormato() {
        String factura = combo1.generarTextoFactura();
        
        assertTrue(factura.contains("\n"), "La factura debe tener saltos de línea");
        
        String[] lineas = factura.split("\n");
        assertTrue(lineas.length >= 3, "La factura debe tener al menos 3 líneas");
        assertTrue(lineas[lineas.length - 1].trim().equals("22050"), "La última línea debe contener el precio");
    }
}