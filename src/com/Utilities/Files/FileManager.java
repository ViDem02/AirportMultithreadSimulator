package com.Utilities.Files;

import com.Utilities.Files.FilesStructures.GeneralFile;
import com.google.gson.Gson;

import java.io.*;

public class FileManager {

    public static String getConfigFilePath(String fileName){
        String configuredPath = System.getProperty("airport.config.path");
        if (configuredPath != null && fileName.equals("config.json")) {
            return configuredPath;
        }
        String root = System.getProperty("user.dir");
        return root+File.separator+"ConfigFiles"+File.separator+fileName;
    }


    public static Object getGsonObject(){
        BufferedReader br = null;
        try {
            FileReader fr = new FileReader(getConfigFilePath("config.json"));
            return new Gson().fromJson(fr, GeneralFile.class);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static GeneralFile getGeneralFile(){
        GeneralFile o = (GeneralFile) getGsonObject();
        assert o != null;
        return o;
    }

    public static void saveGeneralFile(GeneralFile o){
        try{
            Gson gson = new Gson();
            String test = gson.toJson(o);
            File file = new File("config.json");

            FileWriter fw = new FileWriter(file.getAbsoluteFile());
            BufferedWriter bw = new BufferedWriter(fw);
            bw.write(test);
            bw.close();

            System.out.println("DONE SAVING!");
        }catch(IOException e){
            e.printStackTrace();
        }
    }
    

}
