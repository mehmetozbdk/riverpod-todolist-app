package com.ozbudak.yapilacaklar;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Widget'ta kutucuga dokunuldu: is listeden kaybolur. */
public class DoneReceiver extends BroadcastReceiver {
    static final String ID = "id";

    @Override
    public void onReceive(Context c, Intent i) {
        long id = i.getLongExtra(ID, -1);
        if (id >= 0) Store.done(c, id);
    }
}
