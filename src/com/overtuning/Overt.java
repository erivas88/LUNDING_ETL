package com.overtuning;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URL;
import java.nio.charset.Charset;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import org.json.*; 


class MyFormatter extends Formatter {

    private static final DateFormat df = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss.SSS");

    public String format(LogRecord record) {
        StringBuilder builder = new StringBuilder(1000);
        builder.append(df.format(new Date(record.getMillis()))).append(" - ");
        builder.append("[").append(record.getSourceClassName()).append(".");
        builder.append(record.getSourceMethodName()).append("] - ");
        builder.append("[").append(record.getLevel()).append("] - ");
        builder.append(formatMessage(record));
        builder.append(System.lineSeparator());
        return builder.toString();
    }

    public String getHead(Handler h) {
        return super.getHead(h);
    }

    public String getTail(Handler h) {
        return super.getTail(h);
    }
}


public class Overt {
	
	
	  public static class lectura {

	        private String estacion;
	        private String time;
	        private String caudal;
	        private String conductividad;
	        private String nivel;
	        private String ph;
	        private String temperatura;
	        private String volumen;

	        private lectura(String _Estacion, String _Time, String _Caudal, String _Conductividad, String _Nivel, String _PH, String _Temperatura, String _Volumen ) {

	            estacion = _Estacion;
	            time = _Time;
	            caudal = _Caudal;
	            conductividad = _Conductividad;
	            nivel = _Nivel;
	            ph = _PH;
	            temperatura = _Temperatura;
	            volumen = _Volumen;

	        }

	    }
	  
	  public class ConsoleColorExample {
		  
		    public static final String ANSI_RESET = "\u001B[0m";
		    public static final String ANSI_RED = "\u001B[31m";
		    public static final String ANSI_GREEN = "\u001B[32m";
		    public static final String ANSI_YELLOW = "\u001B[33m";
		  
	  }
	  
	  public static class estaciones {

	        private String nombre;
	        private String time;

	        private estaciones(String _Nombre, String _Time ) {

	            nombre = _Nombre;
	            time =_Time;
	            

	        }

	    }
	  
	  public static class notificaciones {

	        private String id;
	        private String time;	        
	        private notificaciones(String _Id, String _Time ) {

	            id = _Id;
	            time =_Time;	            

	        }

	    } 	
	  	 
	public static void main(String[] args) throws SecurityException, IOException ,JSONException {
		// TODO Auto-generated method stub	
		 
		
		 
		 try 
		 {
			 System.out.println("Script for load entries...");
			 configure_logs();
			 url_update();
			 get_estaciones_monitoreo();
			 
		 }catch (Exception e)
		 {
	        
	    	System.out.println("ERROR: "+e);
	    	
	     }
	}
		 
		
	
	
	private static void url_update() throws IOException
	{ 
		Logger logger = Logger.getLogger("etl_log");
		 
		 logger.info("Starting ...");
		 try {
			    System.out.println(ConsoleColorExample.ANSI_YELLOW+"### Conectando a Servicio WEB...###"+ConsoleColorExample.ANSI_RESET);
			    logger.info("Connecting to web service...");
			    String url = Credenciales.URL.URL;
			    JSONObject json = readJsonFromUrl(url);
			    String op1=((String)json.get("estatus"));
			    logger.info("Reply from Web Service : "+op1);
			    System.out.println("\n Web Service Status : "+op1+"\n");
			   
		    } catch (Exception e){
		        
		    	System.out.println("I cant resolve the URL..");
		    	logger.severe("impossible to resolve url "+e);
		    }
	}
	
	
	
	
	 private static void configure_logs() throws SecurityException, IOException {

	        boolean append = false;
	        Logger logger = Logger.getLogger("etl_log");
	        logger.setUseParentHandlers(append);
	        String pathLog = "dat_etl.log";
	        FileHandler fhandler = new FileHandler(pathLog, true);

	        try {

	            logger.addHandler(fhandler);
	            MyFormatter formatter = new MyFormatter();
	            fhandler.setFormatter(formatter);

	        } catch (SecurityException e) {
	            e.printStackTrace();
	            logger.info("error generating LOGS");
	        }

	    }
	 
	public static void get_estaciones_monitoreo()  throws FileNotFoundException {
		
		    Logger logger = Logger.getLogger("etl_log");
	        List < estaciones > estaciones = new ArrayList < estaciones > ();        
	        Calendar fecha = Calendar.getInstance();			
	        String date_file = String.format("%1$tY%1$tm%1$td_%1$tH%1$tM%1$tS", fecha);               
	      
	   	    
	       try {	    	   
	    	    System.out.println(ConsoleColorExample.ANSI_YELLOW+"### Conectando a MLCCSMADATA...###"+ConsoleColorExample.ANSI_RESET+"\n");
	            Class.forName(Credenciales.MYSQL.clase);
	            Connection connection = DriverManager.getConnection(Credenciales.MYSQL.URL, Credenciales.MYSQL.user, Credenciales.MYSQL.pwd);
	            CallableStatement statement = connection.prepareCall("{call ultimas_lecturas()}");
	            boolean hasResults = statement.execute();
	            if (hasResults) {
	                ResultSet rs = statement.getResultSet();
	                while (rs.next()) {
                        
	                	
	                     estaciones.add(new estaciones(rs.getString(2),rs.getString(3)));

	                }
	            
	            }	           
	            
	            statement.close();
	            System.out.println("Se ha obtenido la lista de estaciones");	           
	            connection.close();
	            
	        } catch (Exception e) {

	            System.out.println("error connection to GP database server :"+e);
	            logger.severe("error connection to GP database server : " + e);	            
	            SendMail.send_msg("error-etl", "error connection to GP (step 0) database server : " + e); 

	        }
	       
	        if(estaciones.size()>0)
	        {  
	        	
	         	
	        	  busqueda_lecturas(estaciones);
	        	  
	        }
	        else
	        {
	        	 logger.severe("No se lleno la lista de estaciones.. " );
	        	 System.out.println("No se lleno la lista de estaciones..");
	        }
	       

		
	}
	public static void busqueda_lecturas(List < estaciones > estaciones) throws FileNotFoundException{ 
		
		Logger logger = Logger.getLogger("etl_log");
		String dateInit   = Utils.get_date_start_today();
		String dateFinish =  Utils.get_date_now();
		int encountered = 0;
		List < lectura > lecturas = new ArrayList < lectura > ();		
		Calendar fecha = Calendar.getInstance();		
        String date_file = String.format("%1$tY%1$tm%1$td_%1$tH%1$tM%1$tS", fecha);		
       
		/**************************************************************/
        System.out.println(" for " + (estaciones.size()) + " tags..");		
		/**************************************************************/		
        String URL = Credenciales.SQLSERVER.URL;
	    String database =Credenciales.SQLSERVER.database;
	    String user = Credenciales.SQLSERVER.user;
	    String pwd = Credenciales.SQLSERVER.pwd;	  
	    String SQL;
	    /**********************************************************/	    
	    String connectionUrl = URL + database + user + pwd;	  
	    logger.info(" > ="+ dateInit +" & < ="+ dateFinish ); 
	    	
	   try {
            Class.forName(Credenciales.SQLSERVER.clase);
            Connection con = DriverManager.getConnection(connectionUrl);
            Statement stmt = con.createStatement();
            for (int i = 0; i <= estaciones.size() - 1; i++)
            {
                encountered = 0;             
                SQL = "select  IDEstacion, TIMESTAMP,Caudal,Conductividad,Nivel,PH,Temperatura,VA from dbo.PozosSMA_GPConsultores  where TIMESTAMP > '"+estaciones.get(i).time+"' AND  TIMESTAMP <=  '"+Utils.get_date_now()+"' AND IDEstacion = '"+estaciones.get(i).nombre+"';";
                ResultSet rs = stmt.executeQuery(SQL);
                while (rs.next())
                {
                	
                 
                	 lecturas.add(new lectura(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7),rs.getString(8)));                   
                     encountered++;
                }
               
                System.out.println(ConsoleColorExample.ANSI_GREEN +" Process => " + Utils.percentage(i, estaciones.size() - 1)+ " |  for " +estaciones.get(i).nombre + " > " +estaciones.get(i).time  + " & <"+ Utils.get_date_now()+ " | Result => " + encountered);
            }
           
            con.close();
            System.out.println(ConsoleColorExample.ANSI_RESET +"\n Connection with database SQL Server is closed");
        } catch (Exception e) {
        	
           logger.severe("error connection to MLCC database server " + e);
           System.out.println("error connection to MLCC database server " + e);           
           SendMail.send_msg("error-etl pdbld", "error connection to MLCC database server : " + e); 

        }
        logger.info("total entries encountered in mlcc database : " + lecturas.size());
        System.out.println("total entries encountered : " + lecturas.size());
        
        if(lecturas.size()>0)
        {
        	  load_remote_server(lecturas);
        	  eliminar_notificaciones();
        	
        }
        else
        {        	
             System.out.println("Activando sistema de notificaciones ");
             logger.info("Activando sistema de notificaciones ");
             buscar_notificaciones();
           
        }
        logger.info("finish");
        System.out.println("finish");
      		
		
	}
	public static void eliminar_notificaciones(){
		
		    Logger logger = Logger.getLogger("etl_log"); 		   
	        String SQL;        
	        
	          try{
	        	   Class.forName(Credenciales.MYSQL.clase);	
	        	   Connection connection = DriverManager.getConnection(Credenciales.MYSQL.URL,Credenciales.MYSQL.user, Credenciales.MYSQL.pwd);
		           Statement stmt = connection.createStatement();
		           SQL = "delete from notificaciones";
		           int rs = stmt.executeUpdate(SQL);
	             }
	             catch (Exception e)
	             {
	            	 System.out.println("error connecting to MLCC SQL SERVER " + e);    
	             }
			     logger.info("Eliminadas Notificaciones");
		
	}
	public static void crear_notificacion()
	{		
		    Logger logger = Logger.getLogger("etl_log"); 
		    String SQL;
	        
	        
	          try{
	        	   Class.forName(Credenciales.MYSQL.clase);
	        	   Connection connection = DriverManager.getConnection(Credenciales.MYSQL.URL,Credenciales.MYSQL.user, Credenciales.MYSQL.pwd);
		           Statement stmt = connection.createStatement();
		           SQL = " insert into notificaciones (notificacion_time) values ('"+Utils.get_date_now()+"')";
		           int rs = stmt.executeUpdate(SQL);
	             }
	             catch (Exception e)
	             {
	            	 System.out.println("error al intentar grabar notificacion " + e);
	            	 logger.info("error al intentar grabar notificacion " + e);
	             }
	            logger.info("Notificacion");
	  
	        
		
	}
	public static void  buscar_notificaciones() {
		    Logger logger = Logger.getLogger("etl_log");
		    List < notificaciones > notificaciones = new ArrayList < notificaciones > (); 		
	        String SQL;

	    
	        int encountered=0;
	        
	        
	          try{
		        	   Class.forName(Credenciales.MYSQL.clase);		      
			   
			           /*Connection con = DriverManager.getConnection(MYSQL.URL, MYSQL.user, MYSQL.pwd);*/
			           Connection connection = DriverManager.getConnection(Credenciales.MYSQL.URL,Credenciales.MYSQL.user, Credenciales.MYSQL.pwd);
			           Statement stmt = connection.createStatement();
			           SQL = "select * from notificaciones";
			           ResultSet rs = stmt.executeQuery(SQL);
			           while (rs.next())
		               {
			        	    notificaciones.add(new notificaciones(rs.getString(1), rs.getString(2)));                   
		                    encountered++;
		               }
			           if(encountered>0)
			           {
			        	   System.out.println("notificacion activa desde las "+ notificaciones.get(0).time); 
			        	   logger.info("notificacion activa desde las "+ notificaciones.get(0).time);
			        	   
			        	   returminutes(notificaciones.get(0).time);
			           }
			           if(encountered==0)
			           {
			        	   System.out.println("Activando notificacion en BD");
			        	   logger.info("Activando notificacion en BD");
			        	   crear_notificacion();
			        
			           }
		               
	              }
	             catch (Exception e)
	             {
	            	 System.out.println("error al intentar obtener notificacion " + e);
	            	 logger.info("error al intentar obtener notificacion " + e);
	             }		
		
	}
	
	public java.sql.Date convertJavaDateToSqlDate(java.util.Date date) {
	    return new java.sql.Date(date.getTime());
	}
	
	public static void returminutes(String timedb) throws ParseException {
		
		 Logger logger = Logger.getLogger("etl_log");
		 java.util.Date date1=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(timedb);
		 java.util.Date date2=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(Utils.get_date_now());
		 System.out.println(date1);
		 System.out.println(date2);		 
		 long milliseconds = date2.getTime()-date1.getTime();		 
		 long minutes = (milliseconds / 1000) / 60;		 
		 System.out.println("Alarma activa hace..."+minutes +" minutos");
		 if(minutes>120)
		 {
			 SendMail.send_msg("Alarma - Monitoreo en L�nea - MLCC - PDBLD", "No se han volcado datos desde hace "+minutes+" minutos en el servidor de Monitoreo. \nPlease, DO NOT answer this message, it is an automatic sending");  
			 logger.info("Alarma - Monitoreo en L�nea - MLCC" );
					
		 }
		 else
		 {
			 System.out.println("Alarma - Monitoreo en Linea - MLCC [email no sent]");
			 logger.info("Alarma - Monitoreo en Linea - MLCC [email no sent]" );
			
		 }	

		
	}
		
	 public static void load_remote_server(List < lectura > lecturas) {
		
	        Logger logger = Logger.getLogger("etl_log");    
	       
	        int errores = 0;	        
	        
	        try {
	        	System.out.println(ConsoleColorExample.ANSI_YELLOW+"### Conectando a GPCUMPLIMIENTO...###"+ConsoleColorExample.ANSI_RESET);
	            Class.forName(Credenciales.MYSQL.clase);
	            Connection connection = DriverManager.getConnection(Credenciales.MYSQL.URL,Credenciales.MYSQL.user, Credenciales.MYSQL.pwd);	    
	            logger.info("transforming & sending data encountered to gpserver...");         
	            CallableStatement statement = connection.prepareCall("{call db_insert(?, ?, ?, ?, ?, ? ,?, ?, ?)}");           
	      
	            for (int i = 0; i <= lecturas.size() - 1; i++) {
                        /***********************************************************************************************************************************/
		                /**/System.out.println(ConsoleColorExample.ANSI_YELLOW+" Processing... " + i + " of " + (lecturas.size() - 1) + " tasks  |" + Utils.percentage(i, lecturas.size() - 1));              
		                /***********************************************************************************************************************************/
		                statement.setString(1, lecturas.get(i).estacion);
		                statement.setString(2, Utils.get_date_lector());
		                statement.setString(4, Utils.convert_2f(lecturas.get(i).ph));
		                statement.setString(3, lecturas.get(i).time);		              
		                statement.setString(5, Utils.convert_2f(lecturas.get(i).conductividad));
		                statement.setString(6, Utils.convert_2f(lecturas.get(i).temperatura));
		                statement.setString(7, Utils.convert_2f(lecturas.get(i).caudal));
		                statement.setString(8, Utils.convert_2f(lecturas.get(i).nivel));
		                statement.setString(9, Utils.convert_2f(lecturas.get(i).volumen));

	                try
	                {
	                    statement.execute();
	                    
	                } catch (SQLException e) {
	                   
	                	errores++;
	                    logger.severe("error access db hosting gpcumplimiento.cl:" + e);
	                    System.out.println("error access db hosting gpcumplimiento.cl" + e);

	                }

	            }
	            
	            logger.info(ConsoleColorExample.ANSI_RESET+"Stored procedure called successfully!");
	            statement.close();
	            logger.info("connection with gp database is closed.. ");
	            System.out.println("Stored procedure called successfully!");
	            	            
	            if (errores != 0) {

	                logger.severe("data wasnt sent.. you have " + errores + " errors");

	            } else {

	                logger.info("data was sent successfully..");
	            }
	            logger.info("Bye ;) ");
	            System.out.println("errors : " + errores);
	            System.out.println("finish  : " + Utils.get_date_lector());

	        } catch (Exception e) {

	            e.printStackTrace();
	            System.out.println("error access db hosting gpcumplimiento.cl:" + e);
	            logger.info("error access db hosting gpcumplimiento.cl:" + e);
	            SendMail.send_msg("error-etl", "access db hosting gpcumplimiento.cl : " + e); 
	            
	        }

	    }
	 
		 public static void show_data_server(List < lectura > lecturas)
		 {
		        for (int i = 0; i <= lecturas.size() - 1; i++)
		        {
	
		           System.out.println("estacion: " + lecturas.get(i).estacion + " fecha:" + lecturas.get(i).time + " caudal: " + lecturas.get(i).caudal + " " + "conductividad:" + Utils.convert_ce(lecturas.get(i).conductividad) + " " + "nivel :" + lecturas.get(i).nivel + "ph : " + lecturas.get(i).ph);
		            
		        }
	
		  }
		 public static JSONObject readJsonFromUrl(String url) throws IOException, JSONException {

	          InputStream is = new URL(url).openStream();
	        try {
	          BufferedReader rd = new BufferedReader(new InputStreamReader(is, Charset.forName("UTF-8")));
	          String jsonText = readAll(rd);
	          JSONObject json = new JSONObject(jsonText);
	          return json;
	        } finally {
	          is.close();
	        }
	      }
		 private static String readAll(Reader rd) throws IOException {
		        StringBuilder sb = new StringBuilder();
		        int cp;
		        while ((cp = rd.read()) != -1) {
		          sb.append((char) cp);
		        }
		        return sb.toString();
		      }
	 	 


	
	 
	

}