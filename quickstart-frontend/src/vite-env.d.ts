/// <reference types="vite/client" />
interface ImportMetaEnv { readonly VITE_API_BASE_URL:string; readonly VITE_REGISTER_PATH:string; readonly VITE_LOGIN_PATH:string; readonly VITE_TUTORS_PATH:string; readonly VITE_SUBJECTS_PATH:string; readonly VITE_MY_PROFILE_PATH:string; readonly VITE_INQUIRIES_PATH:string }
interface ImportMeta { readonly env:ImportMetaEnv }