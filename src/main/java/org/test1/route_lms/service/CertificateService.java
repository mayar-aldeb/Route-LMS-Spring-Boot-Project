package org.test1.route_lms.service;

import org.springframework.stereotype.Service;
import org.test1.route_lms.dto.certificate.CertificateResponse;
import org.test1.route_lms.model.Certificate;
import org.test1.route_lms.model.Enrollment;


@Service
public interface CertificateService {

   CertificateResponse getCertificate(String certificateCode);

   Certificate createCertificate(Enrollment enrollment);




}
