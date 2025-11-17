package com.Arduino;

import com.Utilities.Files.FileManager;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class ScriptPython {
    Process mProcess;

    public void sendArduinoMessage(){
        Process process;
        try{
            String path = FileManager.getConfigFilePath("script_python.py");
            process = Runtime.getRuntime().exec(new String[]{path,"arg1","arg2"});
            mProcess = process;
        }catch(Exception e) {
            System.out.println("Exception Raised" + e.toString());
        }
        InputStream stdout = mProcess.getInputStream();
        BufferedReader reader = new BufferedReader(new InputStreamReader(stdout,StandardCharsets.UTF_8));
        String line;
        try{
            while((line = reader.readLine()) != null){
                System.out.println("stdout: "+ line);
            }
        }catch(IOException e){
            System.out.println("Exception in reading output"+ e.toString());
        }
    }

    public static void main(String[] args){
        ScriptPython scriptPython = new ScriptPython();
        scriptPython.sendArduinoMessage();
    }
}