import type {AuthResponse,PageResult,Subject,Tutor} from "./types";
const BASE=(import.meta.env.VITE_API_BASE_URL||"http://localhost:8080").replace(/\/$/,"");
const P={register:import.meta.env.VITE_REGISTER_PATH||"/api/auth/register",login:import.meta.env.VITE_LOGIN_PATH||"/api/auth/login",tutors:import.meta.env.VITE_TUTORS_PATH||"/api/tutors",subjects:import.meta.env.VITE_SUBJECTS_PATH||"/api/subjects",profile:import.meta.env.VITE_MY_PROFILE_PATH||"/api/tutors/me",inquiries:import.meta.env.VITE_INQUIRIES_PATH||"/api/inquiries"};
export const getToken=()=>localStorage.getItem("quickstart_token");
export const saveToken=(t:string)=>localStorage.setItem("quickstart_token",t);
export const clearToken=()=>localStorage.removeItem("quickstart_token");
async function req<T>(path:string,options:RequestInit={}):Promise<T>{const h=new Headers(options.headers);if(!(options.body instanceof FormData))h.set("Content-Type","application/json");const token=getToken();if(token)h.set("Authorization",`Bearer ${token}`);const r=await fetch(BASE+path,{...options,headers:h});const txt=await r.text();let data:any=null;if(txt){try{data=JSON.parse(txt)}catch{data=txt}}if(!r.ok)throw new Error(data?.message||data?.error||`HTTP ${r.status}`);return data as T}
function list<T>(v:T[]|PageResult<T>):T[]{return Array.isArray(v)?v:(v.content||v.items||v.data||[])}
export const register=(v:{name:string;email:string;password:string;role:"STUDENT"|"TUTOR"})=>req<AuthResponse>(P.register,{method:"POST",body:JSON.stringify(v)});
export const login=(v:{email:string;password:string})=>req<AuthResponse>(P.login,{method:"POST",body:JSON.stringify(v)});
export async function subjects(){return list(await req<Subject[]|PageResult<Subject>>(P.subjects))}
export async function tutors(f:{city?:string;subjectId?:string;maxRate?:string;page?:number;size?:number}){const q=new URLSearchParams();Object.entries(f).forEach(([k,v])=>{if(v!==undefined&&v!=="")q.set(k,String(v))});return list(await req<Tutor[]|PageResult<Tutor>>(`${P.tutors}?${q}`))}
export const tutor=(id:number)=>req<Tutor>(`${P.tutors}/${id}`);
export const enquiry=(id:number,message:string)=>req(`${P.inquiries}/tutors/${id}`,{method:"POST",body:JSON.stringify({message})});
export const saveProfile=(v:Record<string,unknown>)=>req(P.profile,{method:"PUT",body:JSON.stringify(v)});
export const tokenFrom=(v:AuthResponse)=>v.token||v.accessToken||v.jwt||v.data?.token||v.data?.accessToken;