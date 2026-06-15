package com.lx.gentleminutes.core.credentials

class FakeCredentialStore(
    private var iflytekCredentials: IFlytekCredentials? = null,
    private var miniMaxCredentials: MiniMaxCredentials? = null,
) : CredentialStore {
    override fun getIFlytekCredentials(): IFlytekCredentials? = iflytekCredentials
    override fun saveIFlytekCredentials(credentials: IFlytekCredentials) {
        iflytekCredentials = credentials
    }
    override fun clearIFlytekCredentials() {
        iflytekCredentials = null
    }
    override fun getMiniMaxCredentials(): MiniMaxCredentials? = miniMaxCredentials
    override fun saveMiniMaxCredentials(credentials: MiniMaxCredentials) {
        miniMaxCredentials = credentials
    }
    override fun clearMiniMaxCredentials() {
        miniMaxCredentials = null
    }
}
