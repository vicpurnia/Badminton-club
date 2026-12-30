 // Coordinates stay in the pre-existing print-safe page transform.
 private void header46(float w,float h){
  Paint brush=new Paint(Paint.ANTI_ALIAS_FLAG);
  Court46.banner(c,brush,w,h,false,0);
  box(0,h-3,w,3,TEAL,0);
  box(0,h-3,w*.19f,3,Court46.LIME,0);
 }
 private void seal46(float x,float y,float size){
  int save=c.save();c.translate(x,y);c.scale(size/32f,size/32f);
  Court46.symbol(c,new Paint(Paint.ANTI_ALIAS_FLAG),Court46.MARK,Court46.LIME);
  c.restoreToCount(save);
 }
