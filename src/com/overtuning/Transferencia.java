package com.overtuning;

import java.io.FileNotFoundException;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.logging.Logger;

import com.overtuning.Overt.ConsoleColorExample;
import com.overtuning.Overt.estaciones;
import com.overtuning.Overt.lectura;

public class Transferencia {
	
	  public static void get_estaciones_monitoreo() throws FileNotFoundException, ClassNotFoundException {

	        Logger logger = Logger.getLogger("etl_log");
	        List < estaciones > estaciones = new ArrayList < estaciones > ();
	        Calendar fecha = Calendar.getInstance();
	        String date_file = String.format("%1$tY%1$tm%1$td_%1$tH%1$tM%1$tS", fecha);
	        try {
	            System.out.println(ConsoleColorExample.ANSI_YELLOW + "### Conectando a MLCCSMADATA...###" + ConsoleColorExample.ANSI_RESET + "\n");
	            Class.forName(Credenciales.MYSQL.clase);
	            Connection connection = DriverManager.getConnection(Credenciales.MYSQL.URL, Credenciales.MYSQL.user, Credenciales.MYSQL.pwd);
	            CallableStatement statement = connection.prepareCall("{call ultimas_lecturas()}");
	            boolean hasResults = statement.execute();
	            if (hasResults) {
	                ResultSet rs = statement.getResultSet();
	                while (rs.next()) 
	                {


	                    estaciones.add(new estaciones(rs.getString(2), rs.getString(3)));

	                }
	            }
	            statement.close();
	            System.out.println("Se ha obtenido la lista de estaciones");
	            connection.close();

	        } catch (Exception e) {

	            System.out.println("error connection to GP database server :" + e);
	            logger.severe("error connection to GP database server : " + e);
	            SendMail.send_msg("error-etl", "error connection to GP (step 0) database server : " + e);

	        }

	        if (estaciones.size() > 0)
	        {
	            Extraccion.busqueda_lecturas(estaciones);

	        }
	        else
	        {
	            logger.severe("No se lleno la lista de estaciones.. ");
	            System.out.println("No se lleno la lista de estaciones..");
	        }

	    }
	  
	  
	  public static void saveLog( String fechahora, int rows, String duration, String host) throws ClassNotFoundException {
	        
		  try {
		        	 Class.forName(Credenciales.MYSQL.clase);
			         Connection connection = DriverManager.getConnection(Credenciales.MYSQL.URL, Credenciales.MYSQL.user, Credenciales.MYSQL.pwd);
			         CallableStatement statement = connection.prepareCall("{call saveLog(?, ?, ?, ?)}");
		             statement.setString(1, fechahora);
		             statement.setInt(2, rows);
		             statement.setString(3, duration);
		             statement.setString(4, host);
		             statement.execute();
	                 System.out.println("Procedimiento almacenado ejecutado correctamente.");
	            
	        }
		   catch (SQLException e) {
	            e.printStackTrace();
	        }
	    }
	
	  
	  
	  
	  
	   public static void load_remote_server(List < lectura > lecturas) {

	        Logger logger = Logger.getLogger("etl_log");

	        int errores = 0;

	        try {
	            System.out.println(ConsoleColorExample.ANSI_YELLOW + "### Conectando a GPCUMPLIMIENTO...###" + ConsoleColorExample.ANSI_RESET);
	            Class.forName(Credenciales.MYSQL.clase);
	            Connection connection = DriverManager.getConnection(Credenciales.MYSQL.URL, Credenciales.MYSQL.user, Credenciales.MYSQL.pwd);
	            logger.info("transforming & sending data encountered to gpserver...");
	            CallableStatement statement = connection.prepareCall("{call db_insert(?, ?, ?, ?, ?, ? ,?, ?, ?)}");

	            for (int i = 0; i <= lecturas.size() - 1; i++)
	            {
	               
	                System.out.println(ConsoleColorExample.ANSI_YELLOW + " Processing... " + i + " of " + (lecturas.size() - 1) + " tasks  |" + Utils.percentage(i, lecturas.size() - 1));
	                statement.setString(1, lecturas.get(i).estacion);
	                statement.setString(2, Utils.get_date_lector());
	                statement.setString(4, Utils.convert_2f(lecturas.get(i).ph));
	                statement.setString(3, lecturas.get(i).time);
	                statement.setString(5, Utils.convert_2f(lecturas.get(i).conductividad));
	                statement.setString(6, Utils.convert_2f(lecturas.get(i).temperatura));
	                statement.setString(7, Utils.ValidacionCaudal(lecturas.get(i).caudal));	 
	                //statement.setFloat(7, Utils.caudal_rule(lecturas.get(i).caudal));
	                statement.setString(8, Utils.convert_2f(lecturas.get(i).nivel));
	                statement.setString(9, Utils.convert_2f(lecturas.get(i).volumen));

	                try
	                {
	                    statement.execute();

	                } catch (SQLException e){

	                    errores++;
	                    logger.severe("error access db hosting gpcumplimiento.cl:" + e);
	                    System.out.println("error access db hosting gpcumplimiento.cl" + e);

	                }

	            }
	            logger.info(ConsoleColorExample.ANSI_RESET + "Stored procedure called successfully!");
	            statement.close();
	            logger.info("connection with gp database is closed.. ");
	            System.out.println("Stored procedure called successfully!");
	            if (errores != 0)
	            {
	                logger.severe("data wasnt sent.. you have " + errores + " errors");

	            }
	            else
	            {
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


	

	
		// TODO Auto-generated method stub
		
	}


	


