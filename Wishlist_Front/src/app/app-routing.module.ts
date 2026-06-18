import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { CatalogoComponent } from './pages/catalog/catalog.component';
import { DeseosComponent } from './pages/wishlist/wishlist.component';
import { MovimientosComponent } from './pages/movements/movements.component';

const routes: Routes = [
  { path: '', redirectTo: '/catalog', pathMatch: 'full' },
  { path: 'catalog', component: CatalogoComponent },
  { path: 'wishlist', component: DeseosComponent },
  { path: 'movements', component: MovimientosComponent },
  { path: '**', redirectTo: '/catalog' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }