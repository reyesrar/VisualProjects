package com.app.protocol;

public class ProtocolUtils {
    public static String buildRequest(
            String className,
            String methodName,
            Object[] args,
            String[] types) {
        StringBuilder sb = new StringBuilder();
        sb.append(className).append("|")
                .append(methodName).append("|");
        for (int i = 0; i < args.length; i++) {
            sb.append(args[i]);
            if (i + 1 < args.length)
                sb.append(";");
        }
        sb.append("|");
        for (int i = 0; i < types.length; i++) {
            sb.append(types[i]);
            if (i + 1 < types.length)
                sb.append(";");
        }
        return sb.toString();
    }

    public static Request parseRequest(String line) {
        String[] parts = line.split("\\|", -1);
        Request req = new Request();
        req.className = parts[0];
        req.methodName = parts[1];
        req.argStrs = parts[2].isEmpty() ? new String[0] : parts[2].split(";", -1);
        req.typeNames = parts[3].isEmpty() ? new String[0] : parts[3].split(";", -1);
        return req;
    }

    public static String buildResponse(String result, String error) {
        return (result == null ? "" : result) + "|" + (error == null ? "" : error);
    }

    public static Response parseResponse(String line) {
        String[] p = line.split("\\|", -1);
        Response r = new Response();
        r.result = p[0].isEmpty() ? null : p[0];
        r.error = p[1].isEmpty() ? null : p[1];
        return r;
    }

    public static Object[] convertArgs(String[] argStrs, String[] typeNames) throws Exception {
        Object[] out = new Object[argStrs.length];
        for (int i = 0; i < argStrs.length; i++) {
            String t = typeNames[i];
            String v = argStrs[i];
            switch (t) {
                case "int":
                    out[i] = Integer.parseInt(v);
                    break;
                case "long":
                    out[i] = Long.parseLong(v);
                    break;
                case "double":
                    out[i] = Double.parseDouble(v);
                    break;
                case "boolean":
                    out[i] = Boolean.parseBoolean(v);
                    break;
                case "String":
                case "java.lang.String":
                    out[i] = v;
                    break;
                default:
                    Class<?> c = Class.forName(t);
                    out[i] = c.getConstructor(String.class).newInstance(v);
            }
        }
        return out;
    }

    public static Class<?>[] resolveTypes(String[] typeNames) throws ClassNotFoundException {
        Class<?>[] out = new Class<?>[typeNames.length];
        for (int i = 0; i < typeNames.length; i++) {
            switch (typeNames[i]) {
                case "int":
                    out[i] = int.class;
                    break;
                case "long":
                    out[i] = long.class;
                    break;
                case "double":
                    out[i] = double.class;
                    break;
                case "boolean":
                    out[i] = boolean.class;
                    break;
                case "String":
                case "java.lang.String":
                    out[i] = String.class;
                    break;
                default:
                    out[i] = Class.forName(typeNames[i]);
            }
        }
        return out;
    }

    public static class Request {
        public String className;
        public String methodName;
        public String[] argStrs;
        public String[] typeNames;
    }

    public static class Response {
        public String result;
        public String error;
    }
}