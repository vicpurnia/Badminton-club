 private int ageInk38(int i,long value){
  return value==0?GRAY:i<1?GREEN:i<3?ink2820(0xff985000):ink2820(0xff983c20);
 }
 private void directory38(){
  background(()->{
   java.time.YearMonth now=java.time.YearMonth.now();
   List<Collections38.Total> all=database.runInTransaction((Callable<List<Collections38.Total>>)()->Collections38.totals(database.dao(),now));
   postRecoveryUi(()->{
    LinearLayout body=col();pad(body,16,12);
    body.addView(text("Private · as of "+now+". Lifetime cash includes advances. Select an active player to collect.",14,DARK,false));
    EditText q=PremiumV283Ui.field(this);q.setHint("Search name or member ID");q.setSingleLine(true);q.setTag("picker:find38");body.addView(q,fill());
    ListView list=new ListView(this);list.setTag("picker:rows38");body.addView(list,new LinearLayout.LayoutParams(-1,0,1));
    AlertDialog dlg=new AlertDialog.Builder(this).setTitle("Collections & lifetime totals").setView(body).setNegativeButton("Close",null).create();
    List<Collections38.Total> shown=new ArrayList<>();
    ArrayAdapter<Collections38.Total> adapter=new ArrayAdapter<Collections38.Total>(this,android.R.layout.simple_list_item_1,shown){
     @Override public View getView(int index,View recycled,ViewGroup parent){
      Collections38.Total t=getItem(index);
      TextView v=text(t.label(),15,t.active?DARK:GRAY,false);v.setTag("picker38:"+t.member.id);pad(v,4,12);return v;
     }
     @Override public boolean isEnabled(int i){return getItem(i).active;}
     @Override public boolean areAllItemsEnabled(){return false;}
    };
    list.setAdapter(adapter);
    Runnable filter=()->{
     String query=q.getText().toString().trim().toLowerCase(Locale.ROOT);shown.clear();
     for(Collections38.Total t:all)if((t.name+" "+t.member.id).toLowerCase(Locale.ROOT).contains(query))shown.add(t);
     adapter.notifyDataSetChanged();list.setSelection(0);
    };
    q.addTextChangedListener(new android.text.TextWatcher(){
     public void beforeTextChanged(CharSequence s,int start,int count,int after){}
     public void onTextChanged(CharSequence s,int start,int before,int count){}
     public void afterTextChanged(android.text.Editable e){filter.run();}
    });
    list.setOnItemClickListener((parent,view,pos,row)->{
     Collections38.Total t=shown.get(pos);if(!t.active||!view.getTag().equals("picker38:"+t.member.id))return;
     dlg.dismiss();collect34(t.member);
    });
    filter.run();dlg.show();dlg.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
    dlg.getWindow().setLayout(-1,-1);
   });
  });
 }
 private void captions38(LinearLayout body,EditText caption,Contribution payment){
  body.addView(text("Payment acknowledgement · optional caption",14,GRAY,false));
  for(boolean hi:new boolean[]{false,true}){
   Button b=secondaryButton(hi?"धन्यवाद · हिन्दी":"Thank you · English",()->{
    String next=Collections38.thanks(payment.id,hi);
    if(caption.getText().length()==0||caption.getText().toString().equals(Collections38.thanks(payment.id,!hi)))caption.setText(next);
    else if(!caption.getText().toString().equals(next))new AlertDialog.Builder(this).setTitle("Replace your caption?")
     .setNegativeButton("Keep editing",null).setPositiveButton("Replace",(d,w)->caption.setText(next)).show();
   });b.setSingleLine(false);b.setTag(hi?"receipt:hi38":"receipt:en38");body.addView(b,fill());
  }
 }
