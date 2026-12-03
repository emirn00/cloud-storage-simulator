package cloudstorage.proxy;

/** Proxy pattern: the Subject role. Implemented by RealContent and the proxies (Elif). */
public interface Content {

    String read();
}
