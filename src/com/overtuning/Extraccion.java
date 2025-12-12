package com.overtuning;
import java.io.FileNotFoundException;
import java.net.InetAddress;
import java.net.URL;
import java.net.HttpURLConnection;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.logging.Logger;

import com.overtuning.Overt.ConsoleColorExample;
import com.overtuning.Overt.estaciones;
import com.overtuning.Overt.lectura;

public class Extraccion {
	
	
	
	 public static String getPublicIP() throws Exception {
	      
	        URL url = new URL("http://checkip.amazonaws.com");
	        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
	        connection.setRequestMethod("GET");

	        BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
	        String publicIP = reader.readLine();

	        reader.close();
	        connection.disconnect();

	        return publicIP;
	    }
	 
	 
	 
	
	
	
	 public static void busqueda_lecturas(List < estaciones > estaciones) throws FileNotFoundException, ClassNotFoundException {

		    long startTime = System.currentTimeMillis();
		    Logger logger = Logger.getLogger("etl_log");
	        String dateInit = Utils.get_date_start_today();
	        String dateFinish = Utils.get_date_now();
	        int encountered = 0;
	        List < lectura > lecturas = new ArrayList < lectura > ();
	        Calendar fecha = Calendar.getInstance();
	        String date_file = String.format("%1$tY%1$tm%1$td_%1$tH%1$tM%1$tS", fecha);
	        System.out.println(" for " + (estaciones.size()) + " tags..");
	     

	        String URL = Credenciales.SQLSERVER.URL;
	        String database = Credenciales.SQLSERVER.database;
	        String user = Credenciales.SQLSERVER.user;
	        String pwd = Credenciales.SQLSERVER.pwd;
	        String SQL;
	        String publicIP = "";

	        /**********************************************************/
	        String connectionUrl = URL + database + user + pwd;
	        logger.info(" > =" + dateInit + " & < =" + dateFinish);

	        try {
	            Class.forName(Credenciales.SQLSERVER.clase);
	            Connection con = DriverManager.getConnection(connectionUrl);
	            Statement stmt = con.createStatement();
	            for (int i = 0; i <= estaciones.size() - 1; i++) {
	                encountered = 0;
	                //SQL = "select  IDEstacion, TIMESTAMP,Caudal,Conductividad,Nivel,PH,Temperatura,VA from dbo.PozosSMA_GPConsultores  where TIMESTAMP > '" + estaciones.get(i).time + "' AND  TIMESTAMP <=  '" + Utils.get_date_now() + "' AND IDEstacion = '" + estaciones.get(i).nombre + "';";
	                SQL = "select  IDEstacion, TIMESTAMP,Caudal,Conductividad,Nivel,PH,Temperatura,VA from dbo.PozosSMA_GPConsultores  where TIMESTAMP > '2024-09-09 00:00:00' AND  TIMESTAMP <=  '2024-09-11 00:00:00' AND IDEstacion = '" + estaciones.get(i).nombre + "';";
	                ResultSet rs = stmt.executeQuery(SQL);
	                while (rs.next()) {


	                    lecturas.add(new lectura(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7), rs.getString(8)));
	                    encountered++;
	                }

	                System.out.println(ConsoleColorExample.ANSI_GREEN + " Process => " + Utils.percentage(i, estaciones.size() - 1) + " |  for " + estaciones.get(i).nombre + " > " + estaciones.get(i).time + " & <" + Utils.get_date_now() + " | Result => " + encountered);
	            }
	            con.close();
	            System.out.println(ConsoleColorExample.ANSI_RESET + "\n Connection with database SQL Server is closed");
	        } catch (Exception e) {

	            logger.severe("error connection to MLCC database server " + e);
	            System.out.println("error connection to MLCC database server " + e);
	            SendMail.send_msg("error-etl pdbld", "error connection to MLCC database server : " + e);

	        }
	        logger.info("total entries encountered in mlcc database : " + lecturas.size());
	        System.out.println("total entries encountered : " + lecturas.size());
	        

	        if (lecturas.size() > 0) {
	            
	        	Transferencia.load_remote_server(lecturas);
	            Notificaciones.eliminar_notificaciones();

	        } else {
	            System.out.println("Activando sistema de notificaciones ");
	            logger.info("Activando sistema de notificaciones ");
	            Notificaciones.buscar_notificaciones();


	        }
	        logger.info("finish");
	        System.out.println("finish");
	       
	        try {
				publicIP = getPublicIP();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				publicIP = "No se pudo resolver";
			}
	       
	        dateFinish = Utils.get_date_now();
	        long endTime = System.currentTimeMillis();
	        long executionTime = endTime - startTime;
	        long finalExecution = (long) (executionTime / 1000.0);
	        String executionTimeString = finalExecution + "";
	        
	        
	        System.out.println("Public IP Address: " + publicIP);
	        System.out.println("Execution Time: " + (executionTime / 1000.0) + " seconds");
	        System.out.println("Fecha: " +  dateFinish);
	        System.out.println("Rows: " +  lecturas.size());
	        Transferencia.saveLog(Utils.get_date_cl(), lecturas.size(),executionTimeString , publicIP);
	        

	    }


}
