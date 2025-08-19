package com.doj.pojo.dao;

public interface RemoteAccountMapperService{
    public int tryLockAccountInTransaction(Long accountId);
}
