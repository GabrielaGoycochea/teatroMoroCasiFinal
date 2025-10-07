package teatromorocasifinal;

import java.util.ArrayList;
import java.util.Scanner;

public class TeatroMoroCasiFinal {

 
    //VARIABLES ESTATICAS GLOBALES
    static String nombreLugar ="Teatro Moro";
    static int capacidadTeatro = 60;
    static int cantEntradasVendidas=0;
    static double totalIngresos =0;
    static ArrayList<String> eventos = new ArrayList<>();
    static ArrayList<String> promociones = new ArrayList<>();
    //ARRAY ANIDADA PARA GUARDAR EL VALOR DE CADA EVENTO
    static ArrayList<ArrayList<String>> ventasPorCadaEvento = new ArrayList<>();
    
    
      //ARREGLOS DE INSTANCIA POR VENTA DE ENTRADA
    static int[]asientoAsignado = new int[capacidadTeatro];
    static String[]nombreCliente = new String[capacidadTeatro];
    static String[]correoCliente = new String[capacidadTeatro];
    static int[]edadCliente = new int[capacidadTeatro];
    static int[]numeroEntrada = new int [capacidadTeatro];
    static String[]ubicacionEntrada = new String [capacidadTeatro];
    static boolean[]dctoEstudiante = new boolean[capacidadTeatro];
    static boolean[]dctoTerceraEdad = new boolean[capacidadTeatro];
    static double[]precioFinal = new double[capacidadTeatro];
    
    //ARREGLOS PARA UBICACIONES
    
    //arreglo 2D [sector][]
    static boolean[][]asientosOcupados = new boolean[3][];
    static String[]ubicacionesDisponibles = {"VIP","PLATEA","GENERAL"};
    static int[]capacidadUbicaciones={18,18,24};
    static int[]valorUbicaciones={35000,25000,15000};
    static int[]ventasPorUbicacion={0,0,0};
    
//FUNCION PARA OBTENER EL INDICE DE UBICACIONES
public static int indiceUbicaciones(String sector){
    for(int i=0;i<ubicacionesDisponibles.length;i++){
        if(ubicacionesDisponibles[i].equalsIgnoreCase(sector)){
            return i;}
        }return -1; //Indice no encontrado.
    }     
    
public static void main(String[] args) {
    Scanner tc =new Scanner(System.in); 
    int opcion =-1;
    
    for (int i = 0; i < 3; i++) {
     asientosOcupados[i]= new boolean[capacidadUbicaciones[i]];   
    }
    
    for (int i = 0; i < capacidadTeatro; i++) {
    asientoAsignado[i] = -1;
    }
    
    encabezadoTeatro();
    eventosTeatro();
    promocionesIniciales();
do{
    mostrarMenu();
    opcion = opcionSeguraAll(tc,"Selecciona una opcion para continuar: ",0,7);
         
    switch(opcion){
        case 1: ventaEntradas(tc);
        break;
        
        case 2: asientosReservados(tc);
        break;
        
        case 3: eliminarVenta(tc);
        break;
        
        case 4: resumenVentas();
        break;

        case 5: imprimeBoleta(tc);
        break;

        case 6: ingresoTotal();
        break;
        
        case 7: mapaAsientosSector(tc);
        break;
        
        case 0: System.out.println("Gracias por usar el Programa. Hasta luego.");
        break;
        
        default: System.out.println("La opcion ingresada no es valida");
    }
    
}while(opcion!=0);

  tc.close();
     
}

public static void encabezadoTeatro(){
System.out.println("====================================================================");
System.out.print("..::Bienvenido al sistema de compra de entradas de "+nombreLugar+"::..");
System.out.println("\n====================================================================");
     }
public static void mostrarMenu(){
    System.out.println("\n===..::MENU::..===");
    System.out.println("1.Comprar Entrada\n2.Reservar Asientos\n3.Eliminar Compra.\n4.Resumen de ventas.\n5.Imprimir Boleta.\n6.Calculo total de ingresos.\n7.Mostrar Asientos.\n0.Salir");
    }          

public static void ventaEntradas(Scanner tc){
    if(cantEntradasVendidas>=capacidadTeatro){System.out.println("Lo Sentimos! No quedan entradas a la venta.");
    return;
}
    //SELECCION DE EVENTO
    System.out.println("..::Selecciona el Evento::..");
    for (int i = 0; i < eventos.size(); i++) {
    System.out.println((i+1)+". "+eventos.get(i));    
    }
    int eventoIndice = opcionSeguraAll(tc,"Elige el numero de tu evento",1,eventos.size())-1;
    
    
    //MOSTRAR UBICACIONES
    System.out.println("\n..::Ubicaciones Disponibles::..");
    for(int i=0;i < ubicacionesDisponibles.length;i++){
    System.out.println("- "+ubicacionesDisponibles[i]);    
}
   //SELECCION DE UBICACION
   String ubicacionElegida;
    int indiceSector=-1;
    
    tc.nextLine();
    
do{
    System.out.println("\nElige tu ubicacion(VIP,PLANTEA O GENERAL) : ");
    ubicacionElegida = tc.nextLine().toUpperCase();
    indiceSector = indiceUbicaciones(ubicacionElegida);
    if(indiceSector==-1){System.out.println("La ubicacion no es valida.Intente nuevamente.");
    }
} while(indiceSector==-1);       
    
//MOSTRAR MAPA DE ASIENTOS
    mostrarAsientosSector(indiceSector);
    
    //VERIFICA SI EL ASIENTO ESTA DISPONIBLE
    int ubicacionDisponible = capacidadUbicaciones[indiceSector] - ventasPorUbicacion[indiceSector];
    if(ubicacionDisponible<=0){System.out.println("No hay entradas disponibles en esta ubicacion");
    return;
}
    //INGRESO DE DATOS CLIENTE
    System.out.println("Indica tu Nombre: ");
    String nombreUser = tc.nextLine().trim();
    
    //DEBERIA VALIDAR EL CORREO CORRECTO
    String correoUser;
do {
    System.out.println("Indica tu correo: ");
    correoUser = tc.nextLine().trim();
    if (!validarCorreo(correoUser)) {
        System.out.println("Correo no válido, intenta de nuevo.");
    }
} while (!validarCorreo(correoUser));
    
    System.out.println("Favor Ingresa tu Edad");
    int edadUser = opcionSeguraAll(tc,"Edad: ",1,100);
    boolean terceraEdad = edadUser>=60;
    
    System.out.println("Eres Estudiante?(S/N)");
    String respuestaEdad = tc.nextLine().trim().toUpperCase();
    boolean estudiante = respuestaEdad.equals("S");
    
    //CALCULAR PRECIO
    
    double precioBase = valorUbicaciones[indiceSector];
    double dctoEdad = 0;
    //DE CUMPLIR CON AMBAS CARACTERISTICAS SE AGREGA UN DCTO DEL 25%
    if(terceraEdad && estudiante){dctoEdad = 0.25;
    }else if(terceraEdad){dctoEdad = 0.15;
    }else if(estudiante){dctoEdad =0.10;}
    
    double precioConDcto = precioBase * (1 - dctoEdad);
    
    //GUARDAR LA VENTA EN UN ARREGLO. 
    int datoGuardado = cantEntradasVendidas; 
    
    nombreCliente[datoGuardado]= nombreUser;
    correoCliente[datoGuardado]= correoUser;
    edadCliente[datoGuardado]= edadUser; 
   
    numeroEntrada[datoGuardado] = cantEntradasVendidas+1;
    ubicacionEntrada[datoGuardado] = ubicacionesDisponibles[indiceSector];
    dctoEstudiante[datoGuardado] = estudiante;
    dctoTerceraEdad[datoGuardado] = terceraEdad;
    precioFinal[datoGuardado] = precioConDcto;
    
    //MARCA EL ASIENTO OCUPADO
    int asientoLibre = moverArregloDisponible(indiceSector);
    if (asientoLibre==-1){System.out.println("No hay asientos disponibles en esta ubicacion");
    return;}
    
    asientosOcupados[indiceSector][asientoLibre]=true;
    asientoAsignado[datoGuardado]= asientoLibre;
    
    
    //ACTUALIZACIONES DE VENTAS Y MONTOS TOTALES
    ventasPorUbicacion[indiceSector]++;
    cantEntradasVendidas++;
    totalIngresos+= precioConDcto;
    
    
    //DESDE AQUI SE UTILIZA LA INFORMACION GUARDADA EN EL ARREGLO PARA CONFIRMAR LA VENTA
    System.out.println("Has comprado tu entrada con exito!");
    System.out.println("Numero de Entrada: "+numeroEntrada[datoGuardado]);
    System.out.println("Ubicacion: "+ubicacionEntrada[datoGuardado]);
    System.out.println("Descuento Aplicado: "+dctosAplicados(estudiante,terceraEdad));
    
    System.out.println("Precio Final: $"+precioFinal[datoGuardado]);
    System.out.println("Gracias por su compra!.");

    
    //REGISTRO DE VENTA EN LA LISTA DEL EVENTO
    String registroPorVentas = "Entrada N: "+numeroEntrada[datoGuardado]+" - "+
                               "Ubicacion: "+ubicacionEntrada[datoGuardado]+" - "+
                               "Precio: "+precioFinal[datoGuardado]+" - "+
                               "Fecha: "+ java.time.LocalDate.now()+
                               " indice: "+ datoGuardado;
    
    ventasPorCadaEvento.get(eventoIndice).add(registroPorVentas);
    
} 
//FIN DE VENTA DE ENTRADAS
    
public static void resumenVentas(){
    if(cantEntradasVendidas==0){System.out.println("Aun no se realizan ventas");
    return;
    }
    
    System.out.println("\n..::Resumen de Ventas::..");
     for (int i=0; i < ubicacionesDisponibles.length; i++){
    System.out.println("Ubicacion "+ubicacionesDisponibles[i]+": "+ventasPorUbicacion[i]+ " entradas vendidas");   
    }
    System.out.println("Total de entradas vendidas: " + cantEntradasVendidas);
    System.out.println("Total de ingresos $"+ totalIngresos);
}//FIN RESUMEN VENTAS

public static void imprimeBoleta(Scanner tc){
    if (cantEntradasVendidas == 0){System.out.println("No hay entradas registradas.");
    return;
    }
    System.out.println("Indica el numero de tu entrada para imprimir tu boleta");
    int numEntradaUser = opcionSeguraAll(tc,"Numero de entrada: ",1,cantEntradasVendidas);
    
  
    boolean encontrada = false;
     for (int i = 0; i < cantEntradasVendidas; i++){
      if(numeroEntrada[i]== numEntradaUser){
          
      boolean estudiante=dctoEstudiante[i];
      boolean terceraEdad=dctoTerceraEdad[i];       
          
    
    System.out.println("\n..::Boleta::..");
    System.out.println("Nombre Cliente: "+nombreCliente[i]);
    System.out.println("Correo: "+correoCliente[i]);
    System.out.println("Edad: "+edadCliente[i]);
    System.out.println("Numero de Entrada: "+numeroEntrada[i]);
    System.out.println("- Ubicacion: "+ubicacionEntrada[i]);
    System.out.println("Descuento Aplicado: "+dctosAplicados(estudiante,terceraEdad));
   
    System.out.println("Precio Final: $"+precioFinal[i]);
    encontrada=true;
    break;
    }   
  }
    if(!encontrada){System.out.println("Numero de entrada no encontrado");} 
}//FIN DE IMPRESION DE BOLETA
    
public static void ingresoTotal(){
    if(cantEntradasVendidas==0){System.out.println("No se han registrado ventas aun");
    return;
    }
    System.out.println("\n..::Calculo de ingresos totales::..");
    for (int i = 0; i < ubicacionesDisponibles.length; i++){
     int cantVentas = ventasPorUbicacion[i];
     int precioUnidad = valorUbicaciones[i];
     int ingresoPorSector = cantVentas * precioUnidad;
     
    System.out.println("Ubicacion: " + ubicacionesDisponibles[i]); 
    System.out.println("- Entradas Vendidas: "+cantVentas);
    System.out.println("- Ingreso Bruto(sin dcto): $"+ingresoPorSector);    
}
    System.out.println("\n Total Recaudado(aplica descuentos): $"+totalIngresos);} 

public static void mostrarAsientosSector(int sector){
    System.out.println("=========================");
    System.out.println("..::Mapa de Asientos::..");
    System.out.println("=========================");
    //FOR ANIDADO
    System.out.println("Ubicacion: "+ubicacionesDisponibles[sector]); 
    
    for (int i = 0;i < asientosOcupados[sector].length;i++) {
    if(asientosOcupados[sector][i]){System.out.print("[X] ");
    }else{System.out.printf("[%02d] ",i+1);}
                
      
     
   //SI EL NUMERO DE ASIENTO ES DIVISIBLE POR 6 SIN RESTO, SALTA 1 LINEA
    if((i+1)%6==0){System.out.println();} 
         
}//FINAL FOR 2
        System.out.println("\n"); 
        
}//FINAL FOR 1

public static void mapaAsientosSector(Scanner tc){
    int sectorElegido = seleccionSector(tc);
    if(sectorElegido==-1)return;
    
    mostrarAsientosSector(sectorElegido);
   
    }
public static void eventosTeatro(){
    eventos.add("Obra de Teatro: Don Quijote");
    ventasPorCadaEvento.add(new ArrayList<>());
    
    
    eventos.add("Presentacion de Danza");
    ventasPorCadaEvento.add(new ArrayList<>());
    
    eventos.add("Stand-up Comedy");
    ventasPorCadaEvento.add(new ArrayList<>());
}
   //AL ESTAR FUERA DE UN BUCLE WHILE NO SE UTILIZA EL BREAK  


//OPCIONES REUTILIZABLES
//LA FUNCION RECIBE 4 PARAMETROS, LEE LA ENTRADA DEL USUARIO, IMPRIME UN MENSAJE AL USUARIO
//TIENE UN VALOR MIN Y UN VALOR MAX PERMITIDO PARA EL INGRESO
public static int opcionSeguraAll(Scanner tc, String mensaje,int min , int max){
    int opcion=-1;
    while(true){
    System.out.println(mensaje);
    String entradaUser = tc.nextLine().trim();
    try{opcion = Integer.parseInt(entradaUser);
     if(opcion < min||opcion >max ){System.out.println("Opcion fuera de rango(" +min+ " a "+max+ ").");
      }else{break;}
    }catch(NumberFormatException e){System.out.println("Opcion no valida.Reintente con un numero.");
    }
}
    return opcion;
}
public static void promocionesIniciales(){
    promociones.add("Estundiante: 10%");
    promociones.add("Tercera Edad: 15%");
    promociones.add("Ambos: 25%");
    }
public static String dctosAplicados(boolean estudiante,boolean terceraEdad){
    if(terceraEdad && estudiante)return "Tercera Edad + Estudiante (25%)";
    if(terceraEdad)return "Tercera Edad(15%)";
    if(estudiante)return "Estudiante(10%)";
    return "No aplica descuento.";
}
    

public static int seleccionSector(Scanner tc){
    System.out.println("..::Selecciona el Sector::..");
    for (int i = 0; i < ubicacionesDisponibles.length; i++) {
    System.out.println((i+1)+". "+ubicacionesDisponibles[i]);    
    }
    int opcion = opcionSeguraAll(tc,"Selecciona el numero del sector: ",1,ubicacionesDisponibles.length); 
    return opcion - 1;
}

public static void asientosReservados(Scanner tc){
    System.out.println("\n..::Reserva de Asientos::..");
    System.out.println("La reserva sera valida los siguientes 5 minutos");
    
    int sectorElegido = seleccionSector(tc);
    if(sectorElegido==-1)return;
    
     mostrarAsientosSector(sectorElegido);
  }

public static void eliminarVenta(Scanner tc){
    if(cantEntradasVendidas==0){
    System.out.println("No hay entradas registradas para eliminar");
    return;
    }
    System.out.println("..::Selecciona el Evento::..");
    for (int i = 0; i < eventos.size(); i++) {
    System.out.println((i+1)+". "+eventos.get(i));    
    }
    int eventoIndice = opcionSeguraAll(tc,"Elige el numero de tu evento",1,eventos.size())-1;  
    ArrayList<String>listaVentas = ventasPorCadaEvento.get(eventoIndice);
    
    if(listaVentas.isEmpty()){System.out.println("Este evento no tiene ventas registradas");
    return;}
    
    System.out.println("..::Ventas Registradas::..");
    for (int i = 0; i < listaVentas.size(); i++){
    System.out.println((i+1)+". "+listaVentas.get(i));
    }   
    //BUCLE DE FOR POR }
    int eliminarOpcion =opcionSeguraAll(tc,"Selecciona la venta que deseas eliminar",1,listaVentas.size())-1;
       
    //MOSTRAR EL INDICE REAL PARA FACILITAR LA ELIMINACION DE ENTRADAS.
    String textoVentas = listaVentas.get(eliminarOpcion);
    //variable aparte
    int indiceVentas = extraerIndice(textoVentas);
    
    if(indiceVentas==-1){System.out.println("No se pudo extraer el indice. Eliminacion Cancelada.");
    return;}
    
    //ACTUALIZAR CONTADOR EN ELIMINACION
    totalIngresos-=precioFinal[indiceVentas];
    int indiceSector = indiceUbicaciones(ubicacionEntrada[indiceVentas]);
    if(indiceSector!=-1){ventasPorUbicacion[indiceSector]--;
    
    int asientoALiberar = asientoAsignado[indiceVentas];
    if (asientoALiberar != -1) {
        asientosOcupados[indiceSector][asientoALiberar] = false;
        asientoAsignado[indiceVentas] = -1;}
}
    
    
    //BUSCAR Y LIBERAR ASIENTO PARA ELIMINACION
        for (int i = 0; i < asientosOcupados[indiceSector].length; i++) {
        if(asientosOcupados[indiceSector][i]){
        asientosOcupados[indiceSector][i]=false;
        break;}    
        } 
    
    // ELIMINAR ARREGLOS Y DESPLAZAR EL 
       for (int i = indiceVentas; i < cantEntradasVendidas - 1; i++) {
       numeroEntrada[i] = numeroEntrada[i + 1];
       ubicacionEntrada[i] = ubicacionEntrada[i + 1];
       dctoEstudiante[i] = dctoEstudiante[i + 1];
       dctoTerceraEdad[i] = dctoTerceraEdad[i + 1];
       precioFinal[i] = precioFinal[i + 1];
       nombreCliente[i] = nombreCliente[i + 1];
       correoCliente[i] = correoCliente[i + 1];
       edadCliente[i] = edadCliente[i + 1];
       asientoAsignado[i] = asientoAsignado[i + 1];  // Mover índice de asiento también
}
        cantEntradasVendidas--;
        
        //NUMERO ENTRADA CONSECUTIVOS
        for (int i = 0; i < cantEntradasVendidas; i++) {
            numeroEntrada[i] = i+1;
        
    }
        
        //Eliminar  lista de ventas del evento
        listaVentas.remove(eliminarOpcion);
        System.out.println("La compra fue eliminada con exito!");
        
        }
public static int extraerIndice(String texto){
        try{ int txt = texto.toLowerCase().lastIndexOf("indice:");
        if(txt == -1)return-1;
        
        String sub = texto.substring(txt+7).trim();
        return Integer.parseInt(sub);}catch(Exception e){
        return-1;    
        }
    }
public static int moverArregloDisponible(int sector){
    for (int i = 0; i < asientosOcupados[sector].length; i++) {
    if(!asientosOcupados[sector][i])return i;    
    }
    return -1; // 
}
public static boolean validarCorreo(String correo){
    return correo.contains("@")&& correo.contains(".");}
}
