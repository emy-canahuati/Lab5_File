package gestion.empleados;
import java.io.RandomAccessFile;
import java.io.File;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;

public class EmpleadoManager {
    private RandomAccessFile rCods, rEmps;
    
    /*Formatos
       Codigos -> codigo.emp
        -int code;
    
       Empleados -> empleado.emp
        -int code;
        -String name;
        -double salary;
        -long fechaContratacion
        -long fechaDespido
    */
    public EmpleadoManager() {
            try{
                File mf=new File("company");
                mf.mkdir();
                
                rCods= new RandomAccessFile("company/codigo.emp", "rw");
                rEmps= new RandomAccessFile("company/empleado.emp", "rw");
                initCodes();
            }catch (IOException e) {
                System.out.println(e.getMessage());
            }
    }
    private void initCodes()throws IOException{
        if(rCods.length()==0) {
            rCods.writeInt(1);//4 bytes
        }
    }
    
    private int getCode() throws IOException{
        rCods.seek(0);
        int code= rCods.readInt();//4 bytes
        rCods.seek(0);
        rCods.writeInt(code+1);//4 bytes
        return code;
    }
    
    public void addEmployee(String name, double salary) throws IOException{
        rEmps.seek(rEmps.length());//size del archivo
        int code= getCode();
        rEmps.writeInt(code);//4 bytes
        rEmps.writeUTF(name);//no se sabe cuantos bytes
        rEmps.writeDouble(salary);//8 bytes
        rEmps.writeLong(Calendar.getInstance().getTimeInMillis());//8 bytes
        rEmps.writeLong(0);//8 bytes
        createEmployeeFolder(code);
    }
    
    private String employeeFolder(int code) {
        return "company/empleado"+code;
        
    }
    
    private RandomAccessFile salesFilefor (int code) throws IOException{
        String dirPadre= employeeFolder(code);
        File folder= new File(dirPadre);
        if(!folder.exists()) {
            folder.mkdir();
        }
        int yearActual=Calendar.getInstance().get(Calendar.YEAR);
        String ruta=dirPadre+"/ventas"+yearActual+".emp";
        return new RandomAccessFile(ruta, "rw");
    }
    
    /*
    Formato
    Ventas -> ventaAno.emp
        -double monto;
        -boolean pago;
    */
    
    private void createSaleFileFor(int code)throws IOException{
        try(RandomAccessFile ryear= salesFilefor(code)){
            if(ryear.length()==0){
                for(int mes=0; mes<12; mes++){
                    ryear.writeDouble(0);
                    ryear.writeBoolean(false);
                }
            }
        }
    }
    
    private void createEmployeeFolder (int code)throws IOException {
        File edir= new File(employeeFolder(code));
        edir.mkdir();
        createSaleFileFor(code);
    }
    
    public void employeeList() throws IOException{
        rEmps.seek(0);
        while(rEmps.getFilePointer()<rEmps.length()) {
            int code= rEmps.readInt(); 
            String name= rEmps.readUTF();
            double salario= rEmps.readDouble();
            Date fecha= new Date(rEmps.readLong());
            if(rEmps.readLong()==0){
                System.out.printf("%-2s - %s- Salario - L. %.2f, Contratado el: %s%n",code,name,salario,fecha);
            }
        }
    }
    
    private boolean isEmployeeActive(int code) throws IOException {
        rEmps.seek(0);
        while(rEmps.getFilePointer()<rEmps.length()) {
            int codeI= rEmps.readInt();
            long pos= rEmps.getFilePointer();
            rEmps.readUTF();
            rEmps.skipBytes(16);
            if(rEmps.readLong()==0 && codeI==code) {
                rEmps.seek(pos);
                return true;
            }
        } return false;
    }
    
    
    public boolean fireEmployee(int code) throws IOException{
        if(isEmployeeActive(code)) {
            String name= rEmps.readUTF();
            rEmps.skipBytes(16);
            rEmps.writeLong(new Date().getTime());
            System.out.println("Despidiendo a "+name);
            return true;
        }
        return false;
    }
    
    public void addSaleToEmployee(int code, double monto) throws IOException{
        if(!isEmployeeActive(code)){
            System.out.println("No se pudo agregar la venta. El empleado con codigo " + code + " no existe o no esta activo.");
            return;
        }
        
        try(RandomAccessFile salesFile= salesFilefor(code)){
            int mesActual=Calendar.getInstance().get(Calendar.MONTH);
            long pos= mesActual*9;
            
            salesFile.seek(pos);
            double ventasActuales= salesFile.readDouble();
            
            salesFile.seek(pos);
            salesFile.writeDouble(ventasActuales + monto);
        }
        
        System.out.printf("Venta de L. %.2f agregada al empleado %d%n",monto,code);
    }
    
    private RandomAccessFile billsFilefor(int code) throws IOException {
        String dirPadre= employeeFolder(code);
        File folder= new File(dirPadre);
        if(!folder.exists()) {
            folder.mkdir();
        }
        String path= dirPadre+"/recibos.emp";
        return new RandomAccessFile(path, "rw");
    }
    
    public boolean isEmployeePayed(int code) throws IOException {
        try(RandomAccessFile salesFile= salesFilefor(code)){
            int mesActual=Calendar.getInstance().get(Calendar.MONTH);
            long pos= mesActual * 9;
            
            salesFile.seek(pos);
            salesFile.skipBytes(8);
            boolean pagado= salesFile.readBoolean();
            return pagado;
        }
    }
    
    public void payEmployee(int code) throws IOException {
        if(!isEmployeeActive(code)) {
            System.out.println("No se pudo pagar");
            return;
        }
        
        if(isEmployeePayed(code)) {
            System.out.println("No se pudo pagar");
            return;
        }
        
        Calendar cal= Calendar.getInstance();
        int year= cal.get(Calendar.YEAR);
        int month= cal.get(Calendar.MONTH);
        
        String name= rEmps.readUTF();
        double salarioBase= rEmps.readDouble();
        rEmps.skipBytes(8);
        
        try(RandomAccessFile billsFile= billsFilefor(code)){
            try(RandomAccessFile salesFile= salesFilefor(code)){
                long posMes= month*9;
                salesFile.seek(posMes);
                double ventas= salesFile.readDouble();

                double sueldo= salarioBase+(ventas*0.10);
                double deduccion= sueldo*0.035;
                double total= sueldo-deduccion;

                billsFile.seek(billsFile.length());
                billsFile.writeLong(Calendar.getInstance().getTimeInMillis());
                billsFile.writeDouble(sueldo);
                billsFile.writeDouble(deduccion);
                billsFile.writeInt(year);
                billsFile.writeInt(month);

                salesFile.seek(posMes+8); 
                salesFile.writeBoolean(true);

                System.out.printf("Empleado: %s se le pago L. %.2f%n",name,total);
            }
        }
    }
    
    public void printEmployee(int code)throws IOException {
        rEmps.seek(0);
        boolean encontrado= false;
        
        while(rEmps.getFilePointer()<rEmps.length()) {
            int codigo= rEmps.readInt();
            String name= rEmps.readUTF();
            double salary= rEmps.readDouble();
            long fechaContratacion= rEmps.readLong();
            long tdate= rEmps.readLong();
            
            if(codigo==code) {
                encontrado= true;
                
                System.out.println("Codigo: " + codigo);
                System.out.println("Nombre: " + name);
                System.out.printf("Salario: %.2f", salary);
                System.out.println("Fecha de contratacion: "+new Date(fechaContratacion));
                
                try(RandomAccessFile salesFile= salesFilefor(code)){
                    salesFile.seek(0);
                    double totalVentas= 0;
                    
                    for(int mes = 0; mes<12; mes++) {
                        double ventas= salesFile.readDouble();
                        boolean pagado= salesFile.readBoolean();
                        System.out.println("Mes " +(mes+1)+" : "+ ventas);
                        totalVentas+= ventas;
                    }
                    
                    System.out.println("Total de ventas del ano: " + totalVentas);
                }
                
                try(RandomAccessFile billsFile= billsFilefor(code)){
                    long totalPagos= billsFile.length()/32;
                    System.out.println("Total de pagos realizados: " + totalPagos);
                } catch (IOException e) {
                    System.out.println("Total de pagos realizados: 0");
                }
                
                break;
            }
        }
        
        if(!encontrado){
            System.out.println("Empleado con codigo " + code + " no encontrado.");
        }
    }
    
}
