import {useEffect,useRef,useState} from 'react';
import styles from './episode-select.module.css';
type Option={id:number;label:string};
export default function EpisodeSelect({tv,value,options,onChange}:{tv:boolean;value:number;options:Option[];onChange:(id:number)=>void}){
 const [open,setOpen]=useState(false);const trigger=useRef<HTMLButtonElement>(null),list=useRef<HTMLDivElement>(null);
 useEffect(()=>{if(!open)return;
  const selected=list.current?.querySelector<HTMLButtonElement>('[aria-selected=true]')??list.current?.querySelector<HTMLButtonElement>('button');selected?.focus();selected?.scrollIntoView({block:'nearest'});
  const back=(event:Event)=>{event.preventDefault();event.stopImmediatePropagation();setOpen(false);trigger.current?.focus();};
  const escape=(event:KeyboardEvent)=>{if(event.key==='Escape')back(event);};
  window.addEventListener('pirateCinemaBack',back,true);window.addEventListener('keydown',escape,true);
  return()=>{window.removeEventListener('pirateCinemaBack',back,true);window.removeEventListener('keydown',escape,true);};
 },[open]);
 if(!tv)return <select data-episode-picker value={value} onChange={event=>onChange(Number(event.target.value))}>{options.map(option=><option key={option.id} value={option.id}>{option.label}</option>)}</select>;
 return <span className={styles.picker}><button data-episode-picker ref={trigger} type="button" className={styles.trigger} aria-haspopup="listbox" aria-expanded={open} onClick={()=>setOpen(!open)}>{options.find(option=>option.id===value)?.label}<span aria-hidden>▾</span></button>{open&&<div role="dialog" aria-modal="true" aria-label="Выбор серии / Episode selection" className={styles.popup}><div ref={list} role="listbox" aria-label="Серии / Episodes" className={styles.list}>{options.map(option=><button type="button" role="option" aria-selected={option.id===value} key={option.id} className={styles.option} onClick={()=>{onChange(option.id);setOpen(false);trigger.current?.focus();}}><span aria-hidden>{option.id===value?'✓':''}</span><span>{option.label}</span></button>)}</div></div>}</span>;
}
