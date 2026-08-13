package com.xc.adapter.crypto;

/**
 * 占位实现，便于模块先编过。现场国密卡/商密库另接。
 */
public class NoOpCryptoProvider implements CryptoProvider {

    @Override
    public String algName() {
        return "none";
    }
}
