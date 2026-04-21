package com.lesheng.bean;

/**
 * 公共返回体
 *
 * @author xphu
 * @version 1.0
 * @date 2022/11/12
 * @company lesheng.com
 **/
public class ErrorMsg
{
    private String errcode;

    private String errmsg;

    private Object data;

    public ErrorMsg()
    {}

    public ErrorMsg(String errcode, String errmsg)
    {
        this.errcode = errcode;
        this.errmsg = errmsg;
    }

    public ErrorMsg(String errcode, String errmsg, Object data)
    {
        this(errcode, errmsg);
        this.data = data;
    }

    public String getErrcode()
    {
        return errcode;
    }

    public void setErrcode(String errcode)
    {
        this.errcode = errcode;
    }

    public String getErrmsg()
    {
        return errmsg;
    }

    public void setErrmsg(String errmsg)
    {
        this.errmsg = errmsg;
    }

    public Object getData()
    {
        return data;
    }

    public void setData(Object data)
    {
        this.data = data;
    }
}
