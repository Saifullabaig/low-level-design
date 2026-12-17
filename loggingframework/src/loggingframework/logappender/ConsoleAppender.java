package loggingframework.logappender;

import loggingframework.LogMessage;

/** Concrete Strategy that writes log records to standard output. */
public class ConsoleAppender implements LogAppender{
    @Override
    public void append(LogMessage message){
        System.out.println(message);
    }
}
