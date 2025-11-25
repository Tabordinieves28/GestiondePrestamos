import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Usuario } from './user.service';
import { Ejemplar } from './ejemplar.service';

export interface Prestamo {
  id: number;
  usuario: Usuario;
  ejemplar: Ejemplar;
  fechaPrestamo: string;
  fechaDevolucion: string;
  devuelto: boolean;
}

export interface PrestamoPayload {
  usuario: { id: number };
  ejemplar: { id: number };
  fechaPrestamo: string;
  fechaDevolucion: string;
  devuelto: boolean;
}

@Injectable({ providedIn: 'root' })
export class LoanService {
  private baseUrl = 'http://localhost:8080';

  constructor(private http: HttpClient) {}

  getAll(): Observable<Prestamo[]> {
    return this.http.get<Prestamo[]>(`${this.baseUrl}/api/prestamos`);
  }

  create(payload: PrestamoPayload): Observable<Prestamo> {
    return this.http.post<Prestamo>(`${this.baseUrl}/api/prestamos`, payload);
  }

  update(id: number, prestamo: PrestamoPayload): Observable<Prestamo> {
    return this.http.put<Prestamo>(`${this.baseUrl}/api/prestamos/${id}`, prestamo);
  }
}

