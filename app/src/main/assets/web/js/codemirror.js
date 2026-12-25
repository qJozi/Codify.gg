/* CodeMirror 6 is loaded from version-pinned ESM packages. If offline, Codity keeps
   its native textarea editor available instead of blocking the workspace. */
(async()=>{
 const badge=document.getElementById('editorEngine');
 try{
  const [cm,html,css,js,json,python,search]=await Promise.all([
   import('https://esm.sh/codemirror@6.0.1'),
   import('https://esm.sh/@codemirror/lang-html@6.4.9'),
   import('https://esm.sh/@codemirror/lang-css@6.3.1'),
   import('https://esm.sh/@codemirror/lang-javascript@6.2.2'),
   import('https://esm.sh/@codemirror/lang-json@6.0.1'),
   import('https://esm.sh/@codemirror/lang-python@6.1.6'),
   import('https://esm.sh/@codemirror/search@6.5.6')
  ]);
  const {EditorView}=await import('https://esm.sh/@codemirror/view@6.36.5');
  const {EditorState}=await import('https://esm.sh/@codemirror/state@6.4.1');
  const {defaultKeymap,indentWithTab}=await import('https://esm.sh/@codemirror/commands@6.8.1');
  const {keymap}=await import('https://esm.sh/@codemirror/view@6.36.5');
  const {oneDark}=await import('https://esm.sh/@codemirror/theme-one-dark@6.1.2');
  const host=document.getElementById('cmEditor'),fallback=document.getElementById('code');
  const langExt={html:html.html(),css:css.css(),javascript:js.javascript(),json:json.json(),python:python.python()};
  let change=()=>{};
  const extensions=lang=>[cm.basicSetup,oneDark,keymap.of([...defaultKeymap,indentWithTab]),EditorView.updateListener.of(u=>{if(u.docChanged)change(u.state.doc.toString());if(u.selectionSet){let p=u.state.selection.main.head,line=u.state.doc.lineAt(p);let el=document.getElementById('cursorInfo');if(el)el.textContent=`Ln ${line.number} · Col ${p-line.from+1}`}}),EditorView.lineWrapping,langExt[lang]||[]];
  const view=new EditorView({parent:host,state:EditorState.create({doc:fallback.value,extensions:extensions('html')})});
  fallback.style.display='none';host.style.display='block';
  window.codityEditor={getValue:()=>view.state.doc.toString(),setValue:v=>view.dispatch({changes:{from:0,to:view.state.doc.length,insert:v||''}}),onChange:f=>change=f,focus:()=>view.focus(),find:()=>search.openSearchPanel(view),setLanguage:l=>view.setState(EditorState.create({doc:view.state.doc,selection:view.state.selection,extensions:extensions(l)}))};
  if(window.codityEditorReady)window.codityEditorReady();
  badge.textContent='CodeMirror 6 · Ready';badge.classList.remove('warn');
 }catch(e){badge.textContent='Offline editor fallback';badge.classList.add('warn');console.warn('CodeMirror unavailable; built-in editor remains active.',e)}
})();
