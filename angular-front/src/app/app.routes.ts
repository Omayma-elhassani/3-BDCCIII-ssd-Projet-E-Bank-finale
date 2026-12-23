import { inject } from '@angular/core';
import { CanActivateFn, Router, Routes } from '@angular/router';
import { Auth } from './auth';

const reserve = (role: string): CanActivateFn => () =>
  inject(Auth).aRole(role) || inject(Router).parseUrl('/');

const client = [reserve('CLIENT')];
const conseiller = [reserve('CONSEILLER')];

export const routes: Routes = [
  {
    path: '', pathMatch: 'full',
    redirectTo: () => (inject(Auth).aRole('CONSEILLER') ? '/conseiller/tableau' : inject(Auth).aRole('CLIENT') ? '/comptes' : '/sans-acces'),
  },
  { path: 'comptes', canActivate: client, loadComponent: () => import('./pages/comptes').then((m) => m.Comptes) },
  { path: 'credit', canActivate: client, loadComponent: () => import('./pages/nouvelle-demande').then((m) => m.NouvelleDemande) },
  { path: 'demandes', canActivate: client, loadComponent: () => import('./pages/mes-demandes').then((m) => m.MesDemandes) },
  { path: 'notifications', canActivate: client, loadComponent: () => import('./pages/notifications').then((m) => m.Notifications) },
  { path: 'telegram', canActivate: client, loadComponent: () => import('./pages/telegram').then((m) => m.Telegram) },
  { path: 'conseiller/tableau', canActivate: conseiller, loadComponent: () => import('./pages/tableau').then((m) => m.TableauDeBord) },
  { path: 'conseiller/demandes', canActivate: conseiller, loadComponent: () => import('./pages/traitement').then((m) => m.Traitement) },
  { path: 'conseiller/audit', canActivate: conseiller, loadComponent: () => import('./pages/audit').then((m) => m.Audit) },
  { path: 'sans-acces', loadComponent: () => import('./pages/sans-acces').then((m) => m.SansAcces) },
  { path: '**', redirectTo: '' },
];
