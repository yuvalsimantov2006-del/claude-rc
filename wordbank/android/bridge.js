<script>
/* WordBank לאנדרואיד: גשר להקראה, לזיהוי דיבור ולהורדת קבצים */
(function(){
if(!window.WBAndroid) return;
var A = window.WBAndroid;
/* --- הקראה --- */
var q = {}, n = 0;
function Utt(t){ this.text = t || ''; this.lang = 'en-US'; this.rate = 1; this.pitch = 1; this.volume = 1; this.voice = null; this.onstart = null; this.onend = null; this.onerror = null; }
var synth = { speaking:false, pending:false, paused:false, onvoiceschanged:null,
  getVoices:function(){ return [{name:'Android English (US)', lang:'en-US', default:true, localService:true, voiceURI:'android-en-US'}]; },
  speak:function(u){ var id = 'u' + (++n); q[id] = u; this.speaking = true; try{ A.speak(String(u.text||''), Number(u.rate)||1, String(u.lang||'en-US'), id); }catch(e){ delete q[id]; } },
  cancel:function(){ q = {}; this.speaking = false; try{ A.stopSpeak(); }catch(e){} },
  pause:function(){}, resume:function(){}, addEventListener:function(){}, removeEventListener:function(){} };
window.SpeechSynthesisUtterance = Utt;
try{ Object.defineProperty(window, 'speechSynthesis', {value:synth, configurable:true}); }catch(e){ window.speechSynthesis = synth; }
window.WBTTS = {
  _start:function(id){ var u = q[id]; if(u && u.onstart) try{ u.onstart({}); }catch(e){} },
  _end:function(id, err){ var u = q[id]; delete q[id]; if(!Object.keys(q).length) synth.speaking = false;
    if(!u) return; try{ if(err){ if(u.onerror) u.onerror({error:'synthesis-failed'}); else if(u.onend) u.onend({}); } else if(u.onend) u.onend({}); }catch(e){} }
};
/* --- זיהוי דיבור --- */
function SR(){ this.lang = 'en-US'; this.continuous = false; this.interimResults = false; this.maxAlternatives = 1; this.onresult = null; this.onerror = null; this.onend = null; this.onstart = null; this.onspeechend = null; }
SR.prototype.start = function(){ if(WBSR.cur && WBSR.cur !== this) { try{ A.cancelListen(); }catch(e){} } WBSR.cur = this; WBSR.done = false; A.startListen(String(this.lang||'en-US'), true); };
SR.prototype.stop = function(){ try{ A.stopListen(); }catch(e){} };
SR.prototype.abort = function(){ try{ A.cancelListen(); }catch(e){} };
SR.prototype.addEventListener = function(t, f){ this['on'+t] = f; };
window.SpeechRecognition = window.webkitSpeechRecognition = SR;
window.WBSR = { cur:null, done:false,
  _start:function(){ var r = this.cur; if(r && r.onstart) try{ r.onstart({}); }catch(e){} },
  _result:function(text, fin){ var r = this.cur; if(!r) return; if(!fin && !r.interimResults) return;
    var alt = {transcript:text, confidence:.9}; var res = [alt]; res.isFinal = !!fin; res.item = function(i){ return this[i]; };
    var list = [res]; list.item = function(i){ return this[i]; };
    try{ if(r.onresult) r.onresult({resultIndex:0, results:list}); }catch(e){ console.error(e); } },
  _error:function(code){ var r = this.cur; if(!r) return; try{ if(r.onerror) r.onerror({error:code}); }catch(e){} this._end(); },
  _end:function(){ var r = this.cur; if(!r || this.done) return; this.done = true; this.cur = null; try{ if(r.onend) r.onend({}); }catch(e){} }
};
/* --- הורדת קבצים (גיבוי, ייצוא) --- */
var click = HTMLAnchorElement.prototype.click;
HTMLAnchorElement.prototype.click = function(){
  var h = this.href || '', name = this.getAttribute('download');
  if(name !== null && (h.indexOf('blob:') === 0 || h.indexOf('data:') === 0)){
    fetch(h).then(function(r){ return r.blob(); }).then(function(b){
      var fr = new FileReader();
      fr.onload = function(){ var s = String(fr.result); A.saveFile(name || 'wordbank-file', String(b.type || 'application/octet-stream').split(';')[0].trim(), s.slice(s.indexOf(',') + 1)); };
      fr.readAsDataURL(b);
    });
    return;
  }
  return click.apply(this, arguments);
};
document.documentElement.classList.add('wb-android');
})();
</script>
