package com.xc.framework.crypto;

/**
 * 国密能力入口。P0 不启用默认登录国密；定制单替换实现即可。
 */
public interface CryptoProvider {

    String algName();
}
