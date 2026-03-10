/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ProgramacionIISemana7;
import java.util.Scanner;
import java.io.IOException;

/**
 *
 * @author axelr
 */
public class Empresa {
    public static void main(String[] args) {
        Scanner lea= new Scanner(System.in);
        EmpleadoManager manager= new EmpleadoManager();
        int opcion= 0;
        
        do {
            System.out.println("\n===== MENU =====");
            System.out.println("1- Agregar un empleado");
            System.out.println("2- Listar empleados no despedidos");
            System.out.println("3- Agregar venta a empleado");
            System.out.println("4- Pagar empleado");
            System.out.println("5- Imprimir empleado");
            System.out.println("6- Despedir a empleado");
            System.out.println("7- Salir");
            System.out.print("Favor escoja una opcion: ");

            opcion = lea.nextInt();
            lea.nextLine(); // limpiar buffer

            try {
                switch (opcion) {
                    case 1: {
                        System.out.print("Ingrese el nombre del empleado: ");
                        String nombre = lea.nextLine();

                        System.out.print("Ingrese el salario del empleado: ");
                        double salario = lea.nextDouble();
                        lea.nextLine();

                        manager.addEmployee(nombre, salario);
                        System.out.println("Empleado agregado correctamente.");
                        break;
                    }

                    case 2: {
                        System.out.println("\n=== LISTA DE EMPLEADOS ACTIVOS ===");
                        manager.employeeList();
                        break;
                    }

                    case 3: {
                        System.out.print("Ingrese el codigo del empleado: ");
                        int codigo = lea.nextInt();

                        System.out.print("Ingrese el monto de la venta: ");
                        double monto = lea.nextDouble();
                        lea.nextLine();

                        manager.addSaleTo(codigo, monto);
                        break;
                    }

                    case 4: {
                        System.out.print("Ingrese el codigo del empleado a pagar: ");
                        int codigo = lea.nextInt();
                        lea.nextLine();

                        boolean pagado = manager.payEmployee(codigo);
                        if (pagado) {
                            System.out.println("Pago realizado correctamente.");
                        } else {
                            System.out.println("No se pudo realizar el pago.");
                        }
                        break;
                    }

                    case 5: {
                        System.out.print("Ingrese el codigo del empleado: ");
                        int codigo = lea.nextInt();
                        lea.nextLine();

                        manager.printEmployee(codigo);
                        break;
                    }

                    case 6: {
                        System.out.print("Ingrese el codigo del empleado a despedir: ");
                        int codigo = lea.nextInt();
                        lea.nextLine();

                        manager.fireEmployee(codigo);
                        break;
                    }

                    case 7: {
                        System.out.println("Saliendo del sistema...");
                        break;
                    }

                    default: {
                        System.out.println("Opcion invalida.");
                    }
                }
            } catch (IOException e) {
                System.out.println("Error de archivo: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Error: entrada invalida.");
                lea.nextLine(); // limpiar buffer si el usuario mete algo incorrecto
            }

        } while (opcion != 7);

        lea.close();
    }
}
