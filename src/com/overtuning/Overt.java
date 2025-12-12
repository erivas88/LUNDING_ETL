package com.overtuning;
import java.io.BufferedReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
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

        public  String estacion;
        public  String time;
        public  String caudal;
        public  String conductividad;
        public  String nivel;
        public  String ph;
        public  String temperatura;
        public  String volumen;
        
        public lectura(String _Estacion, String _Time, String _Caudal, String _Conductividad, String _Nivel, String _PH, String _Temperatura, String _Volumen) {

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

        public String nombre;
        public String time;

        public estaciones(String _Nombre, String _Time) {

            nombre = _Nombre;
            time = _Time;


        }

    }
    public static class notificaciones {

        private String id;
        public String time;
        notificaciones(String _Id, String _Time) {

            id = _Id;
            time = _Time;

        }

    }

    public static void main(String[] args) throws SecurityException, IOException, JSONException {
        // TODO Auto-generated method stub		 
        try {
             System.out.println("Script for load entries...");
             configure_logs();
             url_update();
             } catch (Exception e) {

            System.out.println("ERROR: " + e);
        }
    }
    
    
    private static void JsonIterator() {
    	
    }
    
    private static void process_url() throws IOException {
    	
    	
String urlString = "https://webservice.gpcumplimiento.cl/"; // URL del servicio que devuelve el JSON
        
        try {
         
            URL url = new URL(urlString);           
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            
            // Establecer el método de solicitud a GET
            connection.setRequestMethod("GET");
            
            // Obtener la respuesta del servidor
            int responseCode = connection.getResponseCode();
            
            if (responseCode == HttpURLConnection.HTTP_OK) {
                // Leer la respuesta del servidor
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();
                
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                
                in.close();
                
                // Imprimir la respuesta JSON
                System.out.println(response.toString());
              
            } else {
                System.out.println("Error en la solicitud. Código de respuesta: " + responseCode);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    	
    	
    	
    	
    }
    


    private static void url_update() throws IOException {
    	
        Logger logger = Logger.getLogger("etl_log");
        logger.info("Starting ...");
        try {
        	
	            System.out.println(ConsoleColorExample.ANSI_YELLOW + "### Iniciando Extracción...###" + ConsoleColorExample.ANSI_RESET);
	            logger.info("Starting extraction:...");
	            Transferencia.get_estaciones_monitoreo();
	            //String url = Credenciales.URL.URL;
	            //JSONObject json = readJsonFromUrl(url);
	            //String op1 = ((String) json.get("estatus"));
	            //logger.info("Reply from Web Service : " + op1);
	            //System.out.println("\n Web Service Status : " + op1 + "\n");
	            //Transferencia.get_estaciones_monitoreo();

        } catch (Exception e) {

            System.out.println("error: "+e);
            logger.severe("error : " + e);
            SendMail.send_msg("ETL Warning","error : " + e);
        }
    }

    private static void configure_logs() throws SecurityException, IOException {

        boolean append = false;
        Logger logger = Logger.getLogger("etl_log");
        logger.setUseParentHandlers(append);
        String pathLog = Credenciales.LOGS.PATH_w;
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
    public java.sql.Date convertJavaDateToSqlDate(java.util.Date date) {

        return new java.sql.Date(date.getTime());

    }
    public static void show_data_server(List < lectura > lecturas) {
        for (int i = 0; i <= lecturas.size() - 1; i++) {

            System.out.println("estacion: " + lecturas.get(i).estacion + " fecha:" + lecturas.get(i).time + " caudal: " + lecturas.get(i).caudal + " " + "conductividad:" + Utils.convert_ce(lecturas.get(i).conductividad) + " " + "nivel :" + lecturas.get(i).nivel + "ph : " + lecturas.get(i).ph);

        }

    }
    public static JSONObject readJsonFromUrl(String url) throws IOException, JSONException {

        InputStream is = new URL(url).openStream();
        try
        {
            BufferedReader rd = new BufferedReader(new InputStreamReader(is, Charset.forName("UTF-8")));
            String jsonText = readAll(rd);
            JSONObject json = new JSONObject(jsonText);
            return json;
        }
        finally
        {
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