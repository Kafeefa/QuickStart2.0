export type Role="STUDENT"|"TUTOR"|"ADMIN";
export interface AuthResponse { token?:string; accessToken?:string; jwt?:string; data?:{token?:string;accessToken?:string} }
export interface Subject { id:number; name:string; description?:string }
export interface Tutor { id:number; userId?:number; name?:string; fullName?:string; headline?:string; bio?:string; city?:string; country?:string; experienceYears?:number; hourlyRate?:number; teachingMode?:string; subjects?:Array<Subject|string>; averageRating?:number; rating?:number }
export interface PageResult<T>{content?:T[];items?:T[];data?:T[];totalElements?:number;totalPages?:number}