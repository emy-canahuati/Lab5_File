package gestion.empleados;

import java.io.IOException;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Empresa {

    
    public static void main(String[] args) {
        Scanner entrada= new Scanner(System.in);
        EmpleadoManager mg= new EmpleadoManager();
        int opcion= 0;
        
        do {
            System.out.println("+-------------------------+");
            System.out.println("|           MENU          |");
            System.out.println("+-------------------------+");
            System.out.println("  1. Agregar Empleado");
            System.out.println("  2. Listar Empleados No Despedidos");
            System.out.println("  3. Agregar Venta a Empleado");
            System.out.println("  4. Pagar Empleado");
            System.out.println("  5. Despedir Empleado");
            System.out.println("  6. Reporte de Empleado");
            System.out.println("  7. Salir");
            System.out.print("Escoja una opcion: ");
            
            try {
                opcion= entrada.nextInt();
                entrada.nextLine();
                
                switch (opcion) {
                    case 1:
                        System.out.print("Nombre del empleado: ");
                        String nombre= entrada.nextLine();
                        System.out.print("Salario base: ");
                        double salario= entrada.nextDouble();
                        entrada.nextLine();
                        mg.addEmployee(nombre, salario);
                        System.out.println("Empleado agregado exitosamente.");
                        break;
                    case 2:
                        System.out.println("\n--- Empleados Activos ---");
                        mg.employeeList();
                        break;
                    case 3:
                        System.out.print("Codigo del empleado: ");
                        int codVenta= entrada.nextInt();
                        System.out.print("Monto de la venta: ");
                        double monto= entrada.nextDouble();
                        entrada.nextLine();
                        mg.addSaleToEmployee(codVenta, monto);
                        break;
                    case 4:
                        System.out.print("Codigo del empleado a pagar: ");
                        int codPago= entrada.nextInt();
                        entrada.nextLine();
                        mg.payEmployee(codPago);
                        break;
                    case 5:
                        System.out.print("Codigo del empleado a despedir: ");
                        int codDespedir= entrada.nextInt();
                        entrada.nextLine();
                        mg.fireEmployee(codDespedir);
                        break;
                    case 6:
                        System.out.print("Codigo del empleado para reporte: ");
                        int codReporte= entrada.nextInt();
                        entrada.nextLine();
                        mg.printEmployee(codReporte);
                        break;
                    case 7:
                        System.out.println("Byeee");
                        break;
                    default:
                        System.out.println("Opcion invalida. Intente de nuevo.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Error: Entrada invalida. Ingrese un numero valido.");
                entrada.nextLine();
            } catch (IOException e) {
                System.out.println("Error: " + e.getMessage());
                entrada.nextLine();
            }
            
        } while(opcion!=7);
        
        entrada.close();
    }
    
}
