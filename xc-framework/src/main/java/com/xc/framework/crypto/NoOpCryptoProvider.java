package com.xc.framework.crypto;

import org.springframework.stereotype.Component;

/**
 * 占位实现。现场国密卡/商密库另接。
 */
@Component
public class NoOpCryptoProvider implements CryptoProvider {

    @Override
    public String algName() {
        return "none";
    }
}
