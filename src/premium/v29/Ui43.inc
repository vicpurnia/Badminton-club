 private void member43(Member person){
  background(()->{
   Member43 data=database.runInTransaction((Callable<Member43>)()->new Member43(database.dao(),person.id,java.time.YearMonth.now()));
   postRecoveryUi(()->{
    RunnablePdf render=()->new ClubPdf289().member43(this,data);
    new AlertDialog.Builder(this).setTitle("Private member statement")
     .setMessage(data.name+" · "+data.pages()+" page(s)\nAll recorded payments, advances, donated packs and outstanding fees through "+data.through+". Check the recipient before sharing.")
     .setNegativeButton("Cancel",null).setNeutralButton("Save PDF",(d,w)->savePdf("Member_statement_"+data.through+".pdf",render))
     .setPositiveButton("Preview",(d,w)->previewPdf(render,"Private · member statement","")).show();
   });
  });
 }
 private void greeting43(LinearLayout body,EditText caption,Member member,Contribution payment){
  Button personal=secondaryButton("Personalise thank-you",()->{
   new AlertDialog.Builder(this).setTitle("Include the member’s name?")
    .setItems(new String[]{"English","हिन्दी"},(d,i)->{
     String next=Member43.greeting(member.name,payment.id,i==1);
     if(caption.length()==0)caption.setText(next);
     else new AlertDialog.Builder(this).setTitle("Replace caption?").setMessage(next)
      .setNegativeButton("Keep editing",null).setPositiveButton("Replace",(confirm,w)->caption.setText(next)).show();
    }).setNegativeButton("Cancel",null).show();
  });
  personal.setTag("receipt:personal43");personal.setSingleLine(false);body.addView(personal,fill());
 }
