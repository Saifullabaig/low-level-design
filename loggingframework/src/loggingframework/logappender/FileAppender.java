package loggingframework.logappender;

import loggingframework.LogMessage;

import java.io.FileWriter;
import java.io.IOException;

/**
 * Concrete Strategy that appends log records, one per line, to a file.
 *
 * <p>The file is opened in append mode and closed for every record, which keeps the design
 * simple at the cost of throughput. I/O errors are printed and swallowed so logging never
 * throws into the caller. Not synchronized: concurrent writers may interleave lines.
 */
public class FileAppender implements LogAppender{
    private final String filePath;

    public FileAppender(String filePath){
        this.filePath = filePath;
    }

    @Override
    public void append(LogMessage logMessage) {
        try(FileWriter writer = new FileWriter(filePath, true)){
            writer.write(logMessage.toString() + "\n");
        }catch(IOException e){
            e.printStackTrace();
        }
    }
}
