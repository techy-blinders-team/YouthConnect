import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AdminConcernService, Concern, ConcernUpdate, AdminConcernUpdateRequest } from '../services/admin-concern.service';
import { Pagination } from '@shared/pagination/pagination';
import { pageItems } from '@shared/pagination/paging';

@Component({
  selector: 'app-concerns',
  imports: [CommonModule, ReactiveFormsModule, FormsModule, Pagination],
  templateUrl: './concerns.html',
  styleUrl: './concerns.scss',
})
export class Concerns implements OnInit {
  concerns: Concern[] = [];
  filteredConcerns: Concern[] = [];
  isLoading = false;
  errorMessage: string = '';
  successMessage: string = '';
  searchTerm: string = '';
  selectedTypeFilter: string = 'ALL';
  selectedStatusFilter: string = 'ALL';

  concernTypeFilterOptions = [
    { value: 'ALL',               label: 'All Types' },
    { value: 'PROJECT_CONCERN',   label: 'Project Concern' },
    { value: 'COMMUNITY_CONCERN', label: 'Community Concern' },
    { value: 'SYSTEM_CONCERN',    label: 'System Concern' },
  ];

  concernStatusFilterOptions = [
    { value: 'ALL',         label: 'All Statuses' },
    { value: 'OPEN',        label: 'Open' },
    { value: 'IN_PROGRESS', label: 'In Progress' },
    { value: 'RESOLVED',    label: 'Resolved' },
    { value: 'CLOSED',      label: 'Closed' },
  ];
  concernsCurrentPage = 1;
  concernsItemsPerPage = 9;
  private pendingStatusFilter: string | null = null;

  constructor(
    private adminConcernService: AdminConcernService,
    private router: Router
  ) {}

  ngOnInit() {
    this.pendingStatusFilter = history.state?.statusFilter || null;
    this.loadConcerns();
  }

  loadConcerns() {
    this.isLoading = true;
    this.errorMessage = '';
    
    this.adminConcernService.getAllConcerns().subscribe({
      next: (data) => {
        this.concerns = [...data].sort((a, b) =>
          new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
        );
        this.searchTerm = '';
        this.selectedTypeFilter = 'ALL';
        this.selectedStatusFilter = this.pendingStatusFilter || 'ALL';
        this.pendingStatusFilter = null;
        this.applyFilters();
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Error loading concerns:', error);
        this.errorMessage = 'Failed to load concerns. Please try again.';
        this.isLoading = false;
      }
    });
  }

  onTypeFilterChange(value: string) {
    this.selectedTypeFilter = value;
    this.applyFilters();
  }

  onStatusFilterChange(value: string) {
    this.selectedStatusFilter = value;
    this.applyFilters();
  }

  applyFilters() {
    let result = this.concerns;

    if (this.selectedTypeFilter !== 'ALL') {
      result = result.filter(c => c.typeOfConcern === this.selectedTypeFilter);
    }

    if (this.selectedStatusFilter !== 'ALL') {
      result = result.filter(c => c.status === this.selectedStatusFilter);
    }

    if (this.searchTerm.trim()) {
      const searchLower = this.searchTerm.toLowerCase();
      result = result.filter(c =>
        c.title.toLowerCase().includes(searchLower) ||
        c.description.toLowerCase().includes(searchLower) ||
        c.typeOfConcern.toLowerCase().includes(searchLower)
      );
    }

    this.filteredConcerns = result;
    this.concernsCurrentPage = 1;
  }

  searchConcerns(term: string) {
    this.searchTerm = term;
    this.applyFilters();
  }

  get paginatedConcerns(): Concern[] {
    return pageItems(this.filteredConcerns, this.concernsCurrentPage, this.concernsItemsPerPage);
  }

  updateConcern(concern: Concern) {
    this.router.navigate(['/sk-official/concerns/update', concern.concernId]);
  }

  getConcernTypeDisplay(type: string): string {
    const typeMap: { [key: string]: string } = {
      'PROJECT_CONCERN': 'Project Concern',
      'COMMUNITY_CONCERN': 'Community Concern',
      'SYSTEM_CONCERN': 'System Concern'
    };
    return typeMap[type] || type;
  }

  getStatusClass(status: string): string {
    return status.toLowerCase().replace('_', '-');
  }

  getStatusBadgeClass(status: string): string {
    const statusMap: { [key: string]: string } = {
      'OPEN':        'status-open',
      'IN_PROGRESS': 'status-in-progress',
      'RESOLVED':    'status-resolved',
      'CLOSED':      'status-closed'
    };
    return statusMap[status] || 'status-open';
  }

  getStatusLabel(status: string): string {
    const labelMap: { [key: string]: string } = {
      'OPEN':        'Open',
      'IN_PROGRESS': 'In Progress',
      'RESOLVED':    'Resolved',
      'CLOSED':      'Closed'
    };
    return labelMap[status] || status;
  }

  formatDate(dateString: string): string {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  canSendResponse(status: string): boolean {
    return status !== 'CLOSED';
  }
}


