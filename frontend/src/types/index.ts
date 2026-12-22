export type Role = 'STUDENT' | 'TPO' | 'RECRUITER';

export interface UserInfo {
  userId: number;
  name: string;
  email: string;
  role: Role;
}

export interface AuthResponse extends UserInfo {
  token: string;
  tokenType: string;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface StudentProfile {
  studentId: number;
  userId: number;
  name: string;
  email: string;
  rollNumber: string;
  phoneNumber?: string;
  branch: string;
  graduationYear?: number;
  cgpa?: number;
  activeBacklogs?: number;
  dateOfBirth?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface ProfileCompletion {
  completionPercentage: number;
  totalFields: number;
  completedFields: number;
  missingFields: string[];
}

export type CompanyStatus = 'PENDING' | 'APPROVED' | 'DEACTIVATED';
export interface Company {
  companyId: number;
  companyName: string;
  industry: string;
  description?: string;
  website?: string;
  location?: string;
  companyEmail: string;
  contactNumber?: string;
  status: CompanyStatus;
  createdAt: string;
  updatedAt: string;
}

export interface RecruiterCompany {
  recruiterCompanyId: number;
  userId: number;
  recruiterName: string;
  recruiterEmail: string;
  companyId: number;
  companyName: string;
  designation?: string;
  createdAt: string;
}

export type JobStatus = 'DRAFT' | 'PENDING_APPROVAL' | 'APPROVED' | 'REJECTED' | 'CLOSED';
export type JobType = 'FULL_TIME' | 'INTERNSHIP' | 'PPO' | 'CONTRACT';
export interface Job {
  jobId: number;
  companyId: number;
  companyName: string;
  companyIndustry: string;
  jobTitle: string;
  jobDescription: string;
  jobType: JobType;
  jobLocation: string;
  salaryPackage: number;
  minimumCgpa: number;
  maximumBacklogs: number;
  eligibleBranches: string;
  graduationYear: number;
  applicationDeadline: string;
  jobStatus: JobStatus;
  rejectionReason?: string;
  createdAt: string;
  updatedAt: string;
}

export interface EligibilityCriteria {
  criteriaId: number;
  criteriaName: string;
  minimumCgpa: number;
  maximumBacklogs: number;
  eligibleBranches: string;
  graduationYear?: number;
  requireCompleteProfile: boolean;
  minimumProfileCompletion: number;
  active: boolean;
  description?: string;
}

export interface EligibilityCheck {
  jobId: number;
  jobTitle: string;
  companyName: string;
  eligible: boolean;
  profileCompletionPercentage: number;
  missingFields: string[];
  reasons: string[];
}

export type ApplicationStatus =
  | 'APPLIED' | 'UNDER_REVIEW' | 'SHORTLISTED' | 'REJECTED'
  | 'ASSESSMENT' | 'INTERVIEW' | 'SELECTED' | 'OFFERED' | 'ACCEPTED' | 'DECLINED';

export interface Application {
  applicationId: number;
  studentId: number;
  studentName: string;
  studentEmail: string;
  rollNumber: string;
  branch: string;
  cgpa: number;
  activeBacklogs: number;
  jobId: number;
  jobTitle: string;
  companyId: number;
  companyName: string;
  salaryPackage: number;
  appliedAt: string;
  applicationStatus: ApplicationStatus;
  hasResume: boolean;
  resumeOriginalName?: string;
  recruiterRemarks?: string;
}

export type RoundType = 'ONLINE_ASSESSMENT' | 'TECHNICAL_INTERVIEW' | 'HR_INTERVIEW' | 'GROUP_DISCUSSION' | 'OTHER';
export type RoundStatus = 'SCHEDULED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';
export type RoundResult = 'PENDING' | 'PASSED' | 'FAILED' | 'ABSENT' | 'SHORTLISTED';

export interface RecruitmentRound {
  roundId: number;
  jobId: number;
  jobTitle: string;
  companyName: string;
  roundName: string;
  roundType: RoundType;
  description?: string;
  scheduledAt: string;
  location?: string;
  meetingLink?: string;
  roundOrder: number;
  status: RoundStatus;
}

export interface ApplicationRound {
  applicationRoundId: number;
  applicationId: number;
  studentName: string;
  rollNumber: string;
  roundId: number;
  roundName: string;
  roundType: RoundType;
  roundOrder: number;
  scheduledAt: string;
  location?: string;
  meetingLink?: string;
  result: RoundResult;
  marks?: number;
  feedback?: string;
  evaluatedAt?: string;
}

export interface RecruitmentOverview {
  totalRounds: number;
  scheduledRounds: number;
  inProgressRounds: number;
  completedRounds: number;
  totalEvaluations: number;
  passedCount: number;
  failedCount: number;
  shortlistedCount: number;
  rounds: RecruitmentRound[];
}

export interface NotificationItem {
  notificationId: number;
  title: string;
  message: string;
  notificationType: string;
  isRead: boolean;
  createdAt: string;
}

export interface Announcement {
  announcementId: number;
  title: string;
  message: string;
  targetRole: string;
  createdByName: string;
  createdAt: string;
}

export interface DashboardAnalytics {
  totalRegisteredStudents: number;
  totalStudentProfiles: number;
  completeStudentProfiles: number;
  totalCompanies: number;
  approvedCompanies: number;
  pendingCompanies: number;
  totalActiveJobs: number;
  pendingApprovalJobs: number;
  totalApplications: number;
  selectedStudents: number;
  offeredStudents: number;
  acceptedOffers: number;
  placementPercentage: number;
}

export interface BranchStats {
  branch: string;
  totalStudents: number;
  placedStudents: number;
  placementPercentage: number;
}

export interface CompanyStats {
  companyId: number;
  companyName: string;
  industry: string;
  totalJobs: number;
  totalApplications: number;
  selectedCount: number;
  offeredCount: number;
  acceptedCount: number;
}

export interface FunnelStage {
  stage: string;
  count: number;
}

export interface JobStats {
  jobId: number;
  jobTitle: string;
  companyName: string;
  jobStatus: JobStatus;
  salaryPackage: number;
  totalApplications: number;
  shortlistedCount: number;
  selectedOrOfferedCount: number;
}
