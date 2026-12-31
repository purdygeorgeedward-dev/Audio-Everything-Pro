package com.buddyapps.kokerqualizer;

/** Immutable room controls. Coordinates are fractions of the room; zero depth is the front wall. */
final class VirtualRoom {
    final float width, depth, height, absorption, amount, listenerX, listenerY, leftX, leftY, rightX, rightY;
    VirtualRoom(float w,float d,float h,float a,float mix,float lx,float ly,float sx,float sy,float tx,float ty) {
        width=clamp(w,3,30); depth=clamp(d,3,40); height=clamp(h,2.4f,18);
        absorption=clamp(a,.1f,.9f); amount=clamp(mix,0,1);
        listenerX=clamp(lx,.05f,.95f); listenerY=clamp(ly,.05f,.95f);
        leftX=clamp(sx,.05f,.95f); leftY=clamp(sy,.05f,.95f);
        rightX=clamp(tx,.05f,.95f); rightY=clamp(ty,.05f,.95f);
    }
    static float clamp(float x,float min,float max){return Float.isFinite(x)?Math.max(min,Math.min(max,x)):min;}
    static VirtualRoom preset(int i) {
        switch(i){
            case 1:return new VirtualRoom(16,22,8,.27f,1,.5f,.55f,.22f,.18f,.78f,.18f);
            case 2:return new VirtualRoom(24,35,16,.15f,1,.5f,.52f,.25f,.12f,.75f,.12f);
            case 3:return new VirtualRoom(10,14,5,.32f,1,.5f,.56f,.16f,.2f,.84f,.2f);
            default:return new VirtualRoom(5,7,3,.45f,.85f,.5f,.65f,.2f,.2f,.8f,.2f);
        }
    }
    float[] values(){return new float[]{width,depth,height,absorption,amount,listenerX,listenerY,leftX,leftY,rightX,rightY};}
    VirtualRoom change(int n,float value){float[] a=values();a[n]=value;return new VirtualRoom(a[0],a[1],a[2],a[3],a[4],a[5],a[6],a[7],a[8],a[9],a[10]);}
    VirtualRoom move(int point,float x,float y){int n=5+point*2;return change(n,x).change(n+1,y);}
}
