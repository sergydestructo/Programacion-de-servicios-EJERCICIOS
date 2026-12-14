/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ejercicionotasmediaspsp;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 *
 * @author Alumno Mañana
 */
public class GestorNotas {
    private Path archivo;
    private LinkedHashMap<String, Double> notas = new LinkedHashMap();
    
    public GestorNotas() {
        this.archivo = Path.of("notas.txt");
        this.notas = leerArchivo();
    }
    
    private LinkedHashMap leerArchivo() {
        LinkedHashMap mapaNotas = new LinkedHashMap();
        
        try (BufferedReader lector = Files.newBufferedReader(archivo)) {
            String linea;
            
            while ((linea = lector.readLine()) != null) {
                String[] campos = linea.split(" ");
                
                Nota nota = new Nota(campos[0], Double.parseDouble(campos[1]));
                mapaNotas.put(nota.getNombre(), nota.getNota());
            }
        } catch (IOException e) {
            System.err.println(e);
        }
        
        return mapaNotas;
    }
    
    public String mostrarNotaMedia() {
        double totalNotas = 0;
        
        for (Double nota : notas.values()) {
            totalNotas += nota;
        }
        
        return "NOTA MEDIA: " + totalNotas / notas.values().size();
    }
    
    public String mostrarNotas() {
        String s = "";
        
        for (Map.Entry<String, Double> entrada : notas.entrySet()) {
            String nombre = entrada.getKey();
            Double nota = entrada.getValue();
            
            s += "Nombre: " + nombre + " Nota: " + nota + "\n";
        }
        
        return s;
    }
    
    public String mostrarNotaAlumno(String alumno) {
        if (notas.containsKey(alumno)) {
            return "Nota de " + alumno + ": " + notas.get(alumno);
        } else {
            return "Ese alumno no existe";
        }
    }
    
    public String guardarAlumno(String nombre, double nota) {
        if (notas.containsKey(nombre)) {
            return "Este alumno ya existe";
        }
        
        try {
            Files.writeString(
                    archivo,
                    nombre + " " + nota + "\n",
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
            
            notas.put(nombre, nota);
            
        } catch (IOException e) {
            return "Error al guardar el alumno";    
        }
        
        return "";
    }
    
}
