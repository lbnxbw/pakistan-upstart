package com.pakistan.loan.utils;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;

import com.squareup.picasso.Picasso;
import com.squareup.picasso.Request;
import com.squareup.picasso.RequestHandler;

import java.io.IOException;

// 图片加载方式
public class Base64RequestHandler extends RequestHandler {
    @Override
    public boolean canHandleRequest(Request data) {
        return data.uri != null && "data".equals(data.uri.getScheme());
    }

    @Override
    public Result load(Request request, int networkPolicy) throws IOException {
        String base64 = request.uri.toString();
        String encoded = base64.substring(base64.indexOf(",") + 1);
        byte[] decoded = Base64.decode(encoded, Base64.DEFAULT);
        Bitmap bitmap = BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
        return new Result(bitmap, Picasso.LoadedFrom.DISK);
    }
}