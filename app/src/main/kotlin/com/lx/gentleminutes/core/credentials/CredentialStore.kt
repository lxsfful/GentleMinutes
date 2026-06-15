package com.lx.gentleminutes.core.credentials

interface CredentialStore {
    fun getIFlytekCredentials(): IFlytekCredentials?
    fun saveIFlytekCredentials(credentials: IFlytekCredentials)
    fun clearIFlytekCredentials()
    fun getMiniMaxCredentials(): MiniMaxCredentials?
    fun saveMiniMaxCredentials(credentials: MiniMaxCredentials)
    fun clearMiniMaxCredentials()
}
