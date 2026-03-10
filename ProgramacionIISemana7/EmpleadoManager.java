/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ProgramacionIISemana7;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Calendar;
import java.util.Date;

/**
 *
 * @author axelr
 */
public class EmpleadoManager {
    private RandomAccessFile rcods, remps;
    
    public EmpleadoManager(){
        //Manipular los Exception 
        try{
            //1- Asegurar que el folder company exista
            File fl=new File("company");
            fl.mkdir();
            //2- Instanciar los RAFs dentro de company
            rcods=new RandomAccessFile("company/codigos.emp", "rw");
            remps=new RandomAccessFile("company/empleados.emp", "rw");
            //3-Inicializar el archivo de codigo si es nuevo
            initCode();
        }catch(IOException e){
            System.out.println("Ocurrio un error: "+e.getLocalizedMessage());
        }
    }
    /*
    Formato codigos.emp
    int codigo
    */
    private void initCode()throws IOException{
        if(rcods.length()==0)
            rcods.writeInt(1);
        
    }
    
    private int getCodes()throws IOException{
        rcods.seek(0);
        int code= rcods.readInt();
        rcods.seek(0);
        rcods.writeInt(code+1);
        return code;
    }
    
    /*
    Formato empleado.emp
    int code
    String name
    double salario
    long fechaContra
    long fechaDesp
    */
  
    public void addEmployee(String name, double salary)throws IOException{
        remps.seek(remps.length());
        int code = getCodes();     
        remps.writeInt(code);
        remps.writeUTF(name);
        remps.writeDouble(salary);
        remps.writeLong(Calendar.getInstance().getTimeInMillis());
        remps.writeLong(0);
        
        //Folder
        createEmployeeFolder(code);
    }
    
    
    private void createEmployeeFolder(int code) throws IOException{
        File folder = new File(employeeFolder(code));
        folder.mkdir();
        createYearSalesFileFor(code);
    }
        
        
    private String employeeFolder(int code){
        return "company/empleado"+code;
    }

    
    private RandomAccessFile salesFileFor(int code)throws IOException{
        String dirPadre= employeeFolder(code);
        int year = Calendar.getInstance().get(Calendar.YEAR);
        String dirVentas = dirPadre+"/ventas"+year+".emp";
        return new RandomAccessFile(dirVentas, "rw");
    }
    
    /*
    Formato ventasYear.emp
    double acumularMonto
    boolean siPago
    */
    private void createYearSalesFileFor(int code)throws IOException{
        RandomAccessFile rventas = salesFileFor(code);
        if(rventas.length()==0){
            for(int mes=0; mes<12; mes++){
                rventas.writeDouble(0);
                rventas.writeBoolean(false);
            }
        }
    }
    
    
    /*
    Imprime
    Codigo - Nombre - Salario - Fecha de Contratación
    */
    public void employeeList()throws IOException{
        remps.seek(0);

        while(remps.getFilePointer()<remps.length()){
            int codigo = remps.readInt();
            String name = remps.readUTF();
            double salario = remps.readDouble();
            Date contratacion = new Date(remps.readLong());
            if(remps.readLong()==0){
                System.out.println("Codigo: "+codigo+"|Nombre: "+name+"|Salario: "+salario+"|Fecha de Contratacion: "+contratacion);
            }
        }
    }
    
    private boolean isEmployeeActive(int code)throws IOException{
        remps.seek(code);
        
        while(remps.getFilePointer()<remps.length()){
            int codigo = remps.readInt();
            long posicion = remps.getFilePointer();
            remps.readUTF();
            remps.skipBytes(16);
            if(remps.readLong()==0 && codigo==code){
                remps.seek(posicion);
                return true;
            }
        }
        return false;
    }
    
    public void addSaleTo(int code, double monto)throws IOException{
        if(!isEmployeeActive(code)){
            System.out.println("El empleado esta despedido o no existe.");
            return;
        }
        
        RandomAccessFile rventas = salesFileFor(code);
        
        int mesActual= Calendar.getInstance().get(Calendar.MONTH);
        long posicionBytes= (mesActual *9);
        
        rventas.seek(posicionBytes);
        double acumuladoMes = rventas.readDouble();
        acumuladoMes+= monto;
        rventas.seek(posicionBytes);
        rventas.writeDouble(acumuladoMes);
        boolean siPago = rventas.readBoolean();
        
        System.out.println("Se añadio el monto al mes de "+(mesActual +1)+", monto acumulado es de: "+acumuladoMes+"$.");
    }
    
    public void fireEmployee(int code)throws IOException{
        remps.seek(0);
        
        while(remps.getFilePointer()<remps.length()){
            int codigo=remps.readInt();
            String name = remps.readUTF();
            remps.skipBytes(16);
            long posicion = remps.getFilePointer();
            long fechaDespido = remps.readLong();
            if(codigo==code){
                if(fechaDespido!=0){
                    System.out.println("El empleado ya estaba despedido.");
                    return;
                }else{
                    remps.seek(posicion);
                    remps.writeLong(Calendar.getInstance().getTimeInMillis());
                    System.out.println("El empleado "+name+" a sido despedido.");
                    return;
                }
            }
        }
        System.out.println("Empleado no encontrado.");
    }
    
    private RandomAccessFile billsFileFor(int code)throws IOException{
        String dirPadre= employeeFolder(code);
        String dirRecibos = dirPadre+"/recibos.emp";
        return new RandomAccessFile(dirRecibos, "rw");
    }
    
    public boolean payEmployee(int code) throws IOException{
        if(isEmployeeActive(code) && !isEmployeePayed(code)){
            RandomAccessFile rbills= billsFileFor(code);
            RandomAccessFile rventas = salesFileFor(code);
            
            String name = remps.readUTF();
            double salary = remps.readDouble();
            
            int posMes = (Calendar.getInstance().get(Calendar.MONTH)*9);
            rventas.seek(posMes);
            double ventas = rventas.readDouble();//total de ventas
            double sueldo = salary +(ventas*0.10);
            double deduccion = sueldo*0.035;
            double total = sueldo-deduccion;
                
            rbills.seek(rbills.length());
            rbills.writeLong(Calendar.getInstance().getTimeInMillis());
            rbills.writeDouble(sueldo);
            rbills.writeDouble(deduccion);
            rbills.writeInt(Calendar.getInstance().get(Calendar.YEAR));
            rbills.writeInt(Calendar.getInstance().get(Calendar.MONTH));
                
            rventas.seek(posMes+8);
            rventas.writeBoolean(true);
                
            System.out.println("Empleado "+name+" se le pago Lps."+total);
            return true;
        }  
        System.out.println("No se pudo pagar.");
        return false;
    }
    
    private boolean isEmployeePayed(int code)throws IOException{
        RandomAccessFile rventas = salesFileFor(code);
        
        int posMes = Calendar.getInstance().get(Calendar.MONTH)*9;
        
        rventas.seek(posMes);
        rventas.skipBytes(8);
        
        if(rventas.readBoolean()){
            return true;
        }     
        return false;
    }
    
    public void printEmployee(int code)throws IOException{
        if(isEmployeeActive(code)){
            String name = remps.readUTF();
            double salary = remps.readDouble();
            Date fechaC = new Date(remps.readLong());
            
            System.out.println("Codigo: "+code+"\nNombre: "+
                    name+"\nSalario: "+salary+"\nFecha de contratacion: "+fechaC);
            
            RandomAccessFile rventas= salesFileFor(code);
            rventas.seek(0);
            double total = 0;
            while(rventas.getFilePointer()<rventas.length()){
                int mes=1;
                double monto = rventas.readDouble();
                total+=monto;
                System.out.println("Mes "+mes+":"+monto);
                mes++;
            }       
            System.out.println("Total de ventas del año: "+total); 
            
            RandomAccessFile rbills= billsFileFor(code);
            rbills.seek(0);
            int conteo=0;
            while(rbills.getFilePointer()<rbills.length()){
                rbills.skipBytes(32);
                conteo++;
            }
            System.out.println("Total de pagos realizados: "+conteo);
        }
    }
}
