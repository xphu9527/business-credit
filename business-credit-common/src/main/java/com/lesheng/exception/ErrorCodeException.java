package com.lesheng.exception;

import org.apache.logging.log4j.message.Message;
import org.apache.logging.log4j.message.ParameterizedMessageFactory;

/**
 * 异常码值定义类
 *
 * @author xphu
 * @version 1.0
 * @date 2023/11/27
 * @company lesheng.com
 **/
public class ErrorCodeException extends RuntimeException
{
    private String errcode;

    private Object[] args;

    public ErrorCodeException(String errcode, String message)
    {
        super(message);
        this.errcode = errcode;
    }

    public ErrorCodeException(String errcode, String message, Object... args)
    {
        super(message);
        this.errcode = errcode;
        this.args = args;
    }

    public ErrorCodeException(String errcode, String message, Throwable cause)
    {
        super(message, cause);
        this.errcode = errcode;
    }

    public ErrorCodeException(String errcode, String message, Throwable cause, String... args)
    {
        super(message, cause);
        this.errcode = errcode;
        this.args = args;
    }

    public String getErrcode()
    {
        return errcode;
    }

    public void setErrcode(String errcode)
    {
        this.errcode = errcode;
    }

    public Object[] getArgs()
    {
        return args;
    }

    /**
     * 参数填充
     * @param msg
     * @return
     */
    public String getMessage(String msg)
    {
        if (args == null)
        {
            return msg;
        }
        else
        {
            Message messages = new ParameterizedMessageFactory().newMessage(msg, args);
            return messages.getFormattedMessage();
        }
    }
}
