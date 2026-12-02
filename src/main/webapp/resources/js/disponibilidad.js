(() => {
  const config = document.getElementById('apiConfig');
  const boton = document.getElementById('consultar');
  const salida = document.getElementById('apiResultado');
  if (!config || !boton || !salida) return;
  const campos = ['fecha','inicio','fin'].map(id => document.getElementById(id));
  let solicitud = 0;
  function mostrar(texto, tipo) { salida.className = 'alert alert-' + tipo; salida.textContent = texto; }
  campos.forEach(c => c.addEventListener('change', () => { solicitud++; salida.textContent=''; salida.className=''; boton.disabled=false; }));
  boton.addEventListener('click', async () => {
    const [fecha,inicio,fin] = campos.map(c => c.value);
    if (fecha && fecha < campos[0].min) { mostrar(config.dataset.past,'warning'); return; }
    if (!fecha || Number(fin)<=Number(inicio)) { mostrar(config.dataset.invalid,'warning'); return; }
    const actual=++solicitud; boton.disabled=true; mostrar(config.dataset.loading,'info');
    try {
      const params=new URLSearchParams({fecha,inicio,fin,excluirId:config.dataset.id});
      const r=await fetch(config.dataset.url+'?'+params, {headers:{Accept:'application/json'},cache:'no-store'});
      const datos=await r.json(); if(actual!==solicitud)return;
      if(r.status===400){mostrar(datos.error==='PAST_DATE'?config.dataset.past:config.dataset.invalid,'warning');return;}
      if(!r.ok)throw new Error('API');
      mostrar((datos.disponible?config.dataset.available:config.dataset.unavailable)+' · '+config.dataset.total+': S/ '+datos.total.toFixed(2),datos.disponible?'success':'warning');
    } catch(e){if(actual===solicitud)mostrar(config.dataset.failed,'danger');}
    finally{if(actual===solicitud)boton.disabled=false;}
  });
})();
