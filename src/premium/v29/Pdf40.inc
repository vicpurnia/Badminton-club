    int top=Math.max(397,Math.min(511,350+stride*r.parts.size()));
    if(months!=0){
     Receipt40 grid=new Receipt40(r,months,dates,today,dates?null:new Fees2820(meta,dao.contributions()),member.id);
     left(months+"-month history",28,top,212,19,NAVY,true);
     right("Period total   ₹ "+num(r.total),566,top,318,19,TEAL);
     left(grid.scope,28,top+23,537,14,MUTED,false);
     int cols=months==12?4:3,rows=months/cols;
     float pitch=549f/cols,first=top+37;
     float step=Math.min(140f,((balance?654f:731f)-first)/rows);
     for(int i=0;i<months;i++){
      float x=26+(i%cols)*pitch,y=first+(i/cols)*step;
      String state=grid.states[i];boolean warning=state.equals("Due")||state.equals("Part paid");
      int ink=warning?ALERT:grid.cash[i]>0?TEAL:MUTED;
      float w=pitch-6,h=step-5;
      box(x,y,w,h,warning?0xfffff3e8:grid.cash[i]>0?0xffe7f6f1:LIGHT,5);
      if(h>=53){
       left(grid.labels[i],x+9,y+h*.27f,w-17,Math.min(cols==3?16:13,h*.222f),INK,true);
       right("₹ "+num(grid.cash[i]),x+w-10,y+h*.61f,w-19,Math.min(23,h*.29f),INK);
       left(state,x+9,y+h*.86f,w-17,Math.min(15,h*.2f),ink,true);
      }else{
       left(grid.labels[i],x+5,y+11,w-10,10,INK,true);
       right("₹ "+num(grid.cash[i]),x+w-5,y+23,w-10,11,INK);
       left(state,x+5,y+34,w-10,9,ink,true);
      }
     }
     float note=first+rows*step+16;
     left(dates?"Only exact dates count. No dated cash does not mean a fee is due.":"Includes payments assigned to fee months, even without an exact date.",28,note,540,13,MUTED,false);
     left("The total counts each eligible amount once. Do not add this receipt again.",28,note+19,540,13,MUTED,false);
    }
