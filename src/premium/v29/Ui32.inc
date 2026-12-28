 private void templates32(LinearLayout body,EditText edit,String name,String detail,String shortNote,long amount,java.time.YearMonth period,boolean cumulative){
  String[] drafts={detail,shortNote,Fees32.hindi(name,amount,period,cumulative,false),Fees32.hindi(name,amount,period,cumulative,true)};
  int[] active={0};
  Button size=secondaryButton("Use short reminder",()->{});size.setTag("reminder:short");
  Button language=secondaryButton("हिन्दी में लिखें",()->{});language.setTag("reminder:language");
  for(Button b:new Button[]{language,size}){
   b.setSingleLine(false);body.addView(b,fill());
   b.setOnClickListener(v->{
    int next=active[0]^(b==language?2:1);
    Runnable apply=()->{
     active[0]=next;edit.setText(drafts[next]);language.setText(next>=2?"Use English":"हिन्दी में लिखें");
     size.setText(next>=2?(next==2?"संक्षिप्त संदेश":"विस्तृत संदेश"):(next==0?"Use short reminder":"Use detailed reminder"));
    };
    if(edit.getText().toString().equals(drafts[active[0]]))apply.run();
    else new AlertDialog.Builder(this).setTitle("Replace your edits?").setNegativeButton("Keep editing",null)
     .setPositiveButton("Replace draft",(dlg,w)->apply.run()).show();
   });
  }
 }
 private void attachSuggestion32(EditText who,EditText month,EditText amount,TextView tip,Fees32.Suggestion[] held){
  android.text.TextWatcher clear=new android.text.TextWatcher(){
   public void beforeTextChanged(CharSequence x,int a,int b,int c){}
   public void onTextChanged(CharSequence x,int a,int b,int c){}
   public void afterTextChanged(android.text.Editable x){
    if(held[0]!=null){
     long prior=held[0].due;held[0]=null;
     if(Long.toString(prior).equals(amount.getText().toString()))amount.setText("");
     tip.setText("Player or month changed. Check the amount received.");
    }
   }
  };
  who.addTextChangedListener(clear);month.addTextChangedListener(clear);
 }
 private void apply32(Fees32.Suggestion s,Fees32.Suggestion[] held,EditText month,EditText amount,TextView tip){
  if(s.month==null){tip.setText("No open assessed fees through this month. Check closed months and fee settings.");return;}
  month.setText(s.month);
  String entered=amount.getText().toString().trim();
  if(entered.isEmpty()&&s.due<=1000000000L){amount.setText(Long.toString(s.due));held[0]=s;}
  tip.setText("Next unpaid · "+dateLabel(s.month)+" · "+rupee(s.due)+" due. Confirm the actual payment before saving.");
 }
