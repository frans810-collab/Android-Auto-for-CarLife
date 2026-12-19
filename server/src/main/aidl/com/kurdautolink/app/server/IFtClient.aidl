package com.kurdautolink.app.server;

import com.kurdautolink.app.server.IFtServer;

interface IFtClient {
    void onServer(IFtServer server, String token);
    void onEvent(in Bundle event);
    void onAudio(in byte[] pcm, int sampleRate, int channels);
}



